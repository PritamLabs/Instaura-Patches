package app.morphe.patches.instagram.feed.seekbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.instagram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.instagram.misc.extension.classesLoadingString
import app.morphe.patches.instagram.misc.extension.enableStatus
import app.morphe.patches.instagram.misc.extension.requireStatusMethod
import app.morphe.patches.instagram.misc.extension.jumpTargets
import app.morphe.patches.instagram.misc.extension.localRegisterCount
import app.morphe.patches.instagram.misc.extension.patchLog
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COSMETICS = "$EXTENSION_PACKAGE/cosmetics"
private const val WAVE = "Lcom/facebook/xapp/messaging/feature/audiomessage/waveforms/VoiceVisualizer;"
private const val REFRESH = "Lcom/instagram/ui/widget/refresh/RefreshableNestedScrollingParent;"
private const val CANVAS = "Landroid/graphics/Canvas;"
private const val FN = "Lkotlin/jvm/functions/Function1;"
private const val NODE = "Landroidx/compose/ui/node/LayoutNode;"
private const val HOLDER = "Expected AndroidViewHolder to be attached when observing reads."
private const val DOTS = "typing_indicator_avatar"

private fun Method.params() = parameterTypes.map(CharSequence::toString)
private fun Method.isStatic() = AccessFlags.STATIC.isSet(accessFlags)
private fun Method.hasBody() = implementation != null
private fun skip(surface: String, why: String) { patchLog.warning("Cosmetics V1.1 $surface skipped: $why") }

/** Existing feed seek patch is the activation dependency. No seed from another APK is used. */
internal fun BytecodePatchContext.hookAdditionalCosmetics() {
    hookVoiceRecording()
    hookRefreshCharacters()
    hookTypingCharacters()
}

/** Keep matching local to audio-message waveform views. Never intercept a global Canvas or Compose draw. */
private fun BytecodePatchContext.hookVoiceRecording() {
    val sites = mutableListOf<Method>()
    classDefForEach { owner ->
        val type = owner.type
        val name = type.lowercase()
        if (type != WAVE) {
            if (!name.startsWith("lcom/facebook/") && !name.startsWith("lcom/instagram/")) return@classDefForEach
            if (listOf("audiomessage", "audio_message", "voicemessage", "voice_message", "voiceclip", "voice_clip").none { it in name }) return@classDefForEach
            val simple = name.substringAfterLast('/')
            if ("waveform" !in simple && "voicevisualizer" !in simple && "audiovisualizer" !in simple) return@classDefForEach
            if ("$" in simple || owner.superclass !in setOf("Landroid/view/View;", "Landroid/widget/SeekBar;", "Landroid/widget/ProgressBar;")) return@classDefForEach
        }
        val draw = owner.methods.singleOrNull { it.name == "onDraw" && it.params() == listOf(CANVAS) && it.returnType == "V" && !it.isStatic() && it.hasBody() }
        if (draw != null) sites.add(draw)
    }
    if (sites.isEmpty()) return skip("voice", "no supported voice waveform view on this APK")
    requireStatusMethod("cosmeticVoice")
    var installed = 0
    for (draw in sites) if (installVoiceView(draw)) installed++
    if (installed > 0) enableStatus("cosmeticVoice")
    patchLog.info("Cosmetics voice: $installed supported waveform views installed")
}

private fun BytecodePatchContext.installVoiceView(draw: Method): Boolean {
    val indices = draw.implementation!!.instructions.withIndex().mapNotNull { (i, insn) ->
        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
        val params = ref?.parameterTypes?.map(CharSequence::toString)
        val target = when {
            ref?.name == "drawRect" && params == listOf("F", "F", "F", "F", "Landroid/graphics/Paint;") -> "rect(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;)V" to 6
            ref?.name == "drawRoundRect" && params == listOf("F", "F", "F", "F", "F", "F", "Landroid/graphics/Paint;") -> "rounded(Landroid/graphics/Canvas;FFFFFFLandroid/graphics/Paint;)V" to 8
            ref?.name == "drawRect" && params == listOf("Landroid/graphics/RectF;", "Landroid/graphics/Paint;") -> "rect(Landroid/graphics/Canvas;Landroid/graphics/RectF;Landroid/graphics/Paint;)V" to 3
            ref?.name == "drawRoundRect" && params == listOf("Landroid/graphics/RectF;", "F", "F", "Landroid/graphics/Paint;") -> "rounded(Landroid/graphics/Canvas;Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V" to 5
            ref?.name == "drawPoints" && params == listOf("[F","Landroid/graphics/Paint;") -> "points(Landroid/graphics/Canvas;[FLandroid/graphics/Paint;)V" to 3
            ref?.name == "drawPoints" && params == listOf("[F","I","I","Landroid/graphics/Paint;") -> "points(Landroid/graphics/Canvas;[FIILandroid/graphics/Paint;)V" to 5
            ref?.name == "drawLine" && params == listOf("F","F","F","F","Landroid/graphics/Paint;") -> "line(Landroid/graphics/Canvas;FFFFLandroid/graphics/Paint;)V" to 6
            ref?.name == "drawLines" && params == listOf("[F","Landroid/graphics/Paint;") -> "lines(Landroid/graphics/Canvas;[FLandroid/graphics/Paint;)V" to 3
            ref?.name == "drawLines" && params == listOf("[F","I","I","Landroid/graphics/Paint;") -> "lines(Landroid/graphics/Canvas;[FIILandroid/graphics/Paint;)V" to 5
            else -> null
        }
        if (ref?.definingClass != CANVAS || ref.returnType != "V" || target == null) null
        else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == target.second)
            i to "invoke-static/range { v${insn.startRegister} .. v${insn.startRegister+target.second-1} }, $COSMETICS/VoiceCharacters;->${target.first}"
        else if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction && insn.registerCount == target.second) {
            val registers = listOf(insn.registerC,insn.registerD,insn.registerE,insn.registerF,insn.registerG).take(target.second).joinToString(", ") { "v$it" }
            i to "invoke-static { $registers }, $COSMETICS/VoiceCharacters;->${target.first}"
        } else null
    }
    if (indices.isEmpty() && draw.definingClass != WAVE) return false
    val exits = draw.implementation!!.instructions.withIndex()
        .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (exits.isEmpty() || 0 in draw.jumpTargets()) return false
    val m = mutableClassDefBy(draw.definingClass).methods.single { it.name == draw.name && it.params() == draw.params() }
    for ((at, replacement) in indices) {
        m.replaceInstruction(at, replacement)
    }
    // Keep branches targeting each return on the finish call, even for early exits.
    for (at in exits.asReversed()) {
        m.replaceInstruction(at, "invoke-static {}, $COSMETICS/VoiceCharacters;->finish()V")
        m.addInstructions(at + 1, "return-void")
    }
    m.addInstructions(0, "invoke-static/range { p0 .. p1 }, $COSMETICS/VoiceCharacters;->begin(Landroid/view/View;Landroid/graphics/Canvas;)V")
    patchLog.info("Cosmetics voice: ${draw.definingClass}, ${indices.size} direct waveform calls")
    return true
}

/** Discover the renderer interface using the stable named setter, then only its exact implementers. */
private fun BytecodePatchContext.hookRefreshCharacters() {
    val parent = classDefByOrNull(REFRESH) ?: return skip("refresh", "named parent absent")
    val setter = parent.methods.singleOrNull { it.name == "setRenderer" && !it.isStatic() && it.params().size == 1 && it.returnType == "V" }
        ?: return skip("refresh", "unique renderer setter absent")
    val api = classDefByOrNull(setter.params()[0]) ?: return skip("refresh", "interface absent")
    if (!AccessFlags.INTERFACE.isSet(api.accessFlags)) return skip("refresh", "setter type not interface")
    val draw = api.methods.singleOrNull {
        val p=it.params()
        !it.isStatic() && it.returnType == "V" && p.size == 6 && p[0] == CANVAS &&
            p[1].startsWith("L") && p[2] == REFRESH && p.drop(3) == listOf("F","I","Z")
    } ?: return skip("refresh", "unique renderer draw shape absent")
    val state = api.methods.singleOrNull { !it.isStatic() && it.returnType == "V" && it.params() == listOf("Z") }
        ?: return skip("refresh", "unique state method absent")
    val matches = mutableListOf<Pair<Method,Method>>()
    classDefForEach { c ->
        if (api.type !in c.interfaces) return@classDefForEach
        val d = c.methods.singleOrNull { it.name == draw.name && it.params() == draw.params() && !it.isStatic() &&
            it.returnType == "V" && it.hasBody() && it.localRegisterCount() >= 1 && 0 !in it.jumpTargets() }
        val s = c.methods.singleOrNull { it.name == state.name && it.params() == state.params() && !it.isStatic() &&
            it.returnType == "V" && it.hasBody() && 0 !in it.jumpTargets() }
        if (d != null && s != null) matches.add(d to s)
    }
    if(matches.isEmpty()) return skip("refresh", "no exact paired draw/state implementations")
    requireStatusMethod("cosmeticRefresh")
    for ((d,s) in matches) {
        val c = mutableClassDefBy(d.definingClass)
        val dm = c.methods.single { it.name == d.name && it.params() == d.params() }
        val sm = c.methods.single { it.name == s.name && it.params() == s.params() }
        dm.addInstructionsWithLabels(0, """
            invoke-static/range { p0 .. p6 }, $COSMETICS/RefreshCharacters;->draw(Ljava/lang/Object;Landroid/graphics/Canvas;Ljava/lang/Object;Ljava/lang/Object;FIZ)Z
            move-result v0
            if-eqz v0, :original
            return-void
        """, ExternalLabel("original", dm.getInstruction(0)))
        sm.addInstructions(0, "invoke-static/range { p0 .. p1 }, $COSMETICS/RefreshCharacters;->state(Ljava/lang/Object;Z)V")
    }
    enableStatus("cosmeticRefresh")
    patchLog.info("Cosmetics V1.1 refresh: ${matches.size} paired renderers")
}

/** Same semantic anchors as the upstream finder, but resolve the exact target at patch time. */
private fun BytecodePatchContext.hookTypingCharacters() {
    val dots = classesLoadingString(DOTS).flatMap { it.methods }.filter {
        val p=it.params()
        it.isStatic() && it.returnType=="V" && p.size==4 && p[0].startsWith("L") &&
            p.drop(2)==listOf("I","I") && classDefByOrNull(p[1])?.let { c -> AccessFlags.INTERFACE.isSet(c.accessFlags) }==true &&
            it.hasBody() && it.localRegisterCount()>=6 && 0 !in it.jumpTargets()
    }.singleOrNull() ?: return skip("typing", "unique anchored dots composition with six local registers absent")
    val holders = classesLoadingString(HOLDER).map { it.type }.toSet()
    if(holders.isEmpty()) return skip("typing", "AndroidView holder anchor absent")
    val children = mutableSetOf<String>()
    classDefForEach { c -> if(c.superclass in holders) children.add(c.type) }
    if(children.isEmpty()) return skip("typing", "AndroidView holder subclass absent")
    val params=dots.params().take(2)+listOf(FN,FN,"I","I")
    val views=mutableListOf<Method>()
    classDefForEach { c ->
        if(c.methods.any { it.params()==listOf(NODE)&&it.returnType in children }) {
            c.methods.filterTo(views) { it.isStatic()&&it.returnType=="V"&&it.params()==params&&it.hasBody() }
        }
    }
    val view=views.singleOrNull() ?: return skip("typing", "AndroidView candidate missing or ambiguous")
    val owner=view.definingClass.removePrefix("L").removeSuffix(";").replace('/','.')
    // Reject names requiring Smali escaping, rather than writing an invalid string literal.
    if(!owner.matches(Regex("[A-Za-z0-9_.$]+"))||!view.name.matches(Regex("[A-Za-z0-9_$]+")))
        return skip("typing", "unusual AndroidView descriptor")
    requireStatusMethod("cosmeticTyping")
    val m=mutableClassDefBy(dots.definingClass).methods.single { it.name==dots.name&&it.params()==dots.params() }
    m.addInstructionsWithLabels(0, """
        move-object/from16 v0, p0
        move-object/from16 v1, p1
        move/from16 v2, p2
        move/from16 v3, p3
        const-string/jumbo v4, "$owner"
        const-string/jumbo v5, "${view.name}"
        invoke-static/range { v0 .. v5 }, $COSMETICS/TypingCharacters;->draw(Ljava/lang/Object;Ljava/lang/Object;IILjava/lang/String;Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :original
        return-void
    """, ExternalLabel("original", m.getInstruction(0)))
    enableStatus("cosmeticTyping")
    patchLog.info("Cosmetics V1.1 typing: ${dots.definingClass}->${dots.name} uses $owner.${view.name}")
}
