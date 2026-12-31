/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.settings;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Small, resolution-independent outline icons shared by the menu, tab strip and glass preview. */
public final class LineArt extends Drawable {
    private final String key;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path shape=new Path();
    public LineArt(String icon,int color){
        key=icon;p.setColor(color);p.setStrokeWidth(1.75f);p.setStyle(Paint.Style.STROKE);
        p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeCap(Paint.Cap.ROUND);
        switch(key){
            case "house":
                shape.moveTo(3,20);shape.lineTo(3,10);shape.quadTo(3,9,4,8);
                shape.lineTo(10,3);shape.quadTo(12,1.4f,14,3);shape.lineTo(20,8);
                shape.quadTo(21,9,21,10);shape.lineTo(21,20);shape.quadTo(21,21,20,21);
                shape.lineTo(15,21);shape.lineTo(15,15);shape.cubicTo(15,11,9,11,9,15);
                shape.lineTo(9,21);shape.lineTo(4,21);shape.quadTo(3,21,3,20);shape.close();break;
            case "send":
                line(10,14,3,8,21,3,16,21,10,14,21,3);break;
            case "play":
                line(10,7,15,10,10,13,10,7);break;
            case "restart":case "history":line(2,3,2,8,7,8);break;
            case "code":line(7,6,1.5f,12,7,18);line(17,6,22.5f,12,17,18);line(14,3,10,21);break;
            case "save":line(12,2,12,13);line(6.5f,8,12,13.5f,17.5f,8);
                shape.moveTo(2,15);shape.lineTo(2,19);shape.quadTo(2,21,4,21);shape.lineTo(20,21);
                shape.quadTo(22,21,22,19);shape.lineTo(22,15);break;
            case "gallery":
                line(2.5f,15,7.6f,10,11,13,13.4f,11,17.5f,15);
                shape.moveTo(11,3);shape.lineTo(5,3);shape.quadTo(2,3,2,6);shape.lineTo(2,15);
                shape.quadTo(2,18,5,18);shape.lineTo(15,18);shape.quadTo(18,18,18,15);shape.lineTo(18,10);
                shape.moveTo(7,22);shape.lineTo(17,22);shape.quadTo(22,22,22,17);shape.lineTo(22,13);
                line(18,1,19.2f,4,22,5,19.2f,6,18,9,16.8f,6,14,5,16.8f,4,18,1);break;
            case "move":
                for(int i=0;i<4;i++){
                    Path arrow=new Path();arrow.moveTo(8,6);arrow.lineTo(12,2);arrow.lineTo(16,6);
                    arrow.moveTo(12,2);arrow.lineTo(12,10);
                    Matrix rot=new Matrix();rot.setRotate(i*90,12,12);shape.addPath(arrow,rot);
                }break;
            case "back":line(10,4,2,12,10,20);line(2,12,22,12);break;
            case "trash":line(2,6,22,6);line(8,6,8,3,16,3,16,6);
                line(4,6,5,21,19,21,20,6);line(10,10,10,17);line(14,10,14,17);break;
            case "bubble":
                shape.moveTo(19.7f,16.2f);shape.cubicTo(23.5f,8.4f,17.7f,2.2f,11.8f,2.2f);
                shape.cubicTo(-1,2.2f,-1,21,11.8f,21);shape.quadTo(14,21,16.1f,20.1f);
                shape.lineTo(21.2f,21.5f);shape.close();line(9,15,12,8,15,15);line(10.5f,13,13.5f,13);break;
            case "gear":
                for(int i=0;i<6;i++){
                    for(int j=0;j<4;j++){
                        double theta=(i*60+new double[]{-20,-12,12,20}[j])*Math.PI/180;
                        float r=(j==1||j==2)?10.5f:8.5f;
                        float x=12+(float)Math.cos(theta)*r,y=12+(float)Math.sin(theta)*r;
                        if(i==0&&j==0)shape.moveTo(x,y);else shape.lineTo(x,y);
                    }
                }shape.close();break;
            default:break;
        }
    }
    private void line(float... points){
        shape.moveTo(points[0],points[1]);
        for(int i=2;i<points.length;i+=2)shape.lineTo(points[i],points[i+1]);
    }
    @Override public void draw(Canvas c){
        Rect b=getBounds();int save=c.save();float side=Math.min(b.width(),b.height());
        c.translate(b.exactCenterX()-side/2,b.exactCenterY()-side/2);c.scale(side/24f,side/24f);
        c.drawPath(shape,p);
        switch(key){
            case "gear":c.drawCircle(12,12,4,p);break;
            case "history":
                c.drawArc(2,2,22,22,202,239,false,p);c.drawArc(2,2,22,22,96,23,false,p);
                c.drawArc(2,2,22,22,135,22,false,p);c.drawArc(2,2,22,22,172,10,false,p);
                c.drawLine(12,7,12,12,p);c.drawLine(12,12,15.5f,15,p);break;
            case "restart":c.drawArc(2,2,22,22,204,316,false,p);break;
            case "gallery":c.drawCircle(7,7,1,p);break;
            case "play":c.drawRoundRect(4.5f,2.5f,19.5f,21.5f,3,3,p);c.drawLine(9,17,15,17,p);break;
            case "search":c.drawCircle(10.5f,10.5f,8,p);c.drawLine(16.2f,16.2f,21.6f,21.6f,p);break;
            case "person":c.drawCircle(12,12,10,p);c.drawCircle(12,9,3,p);c.drawArc(6,14,18,24,184,173,false,p);break;
            case "smile":c.drawCircle(12,12,10,p);c.drawPoint(8.5f,10,p);c.drawPoint(15.5f,10,p);
                c.drawArc(7,9,17,17,26,128,false,p);break;
            case "world":c.drawCircle(12,12,10,p);c.drawOval(7.5f,2,16.5f,22,p);c.drawLine(2,12,22,12,p);break;
            default:break;
        }
        c.restoreToCount(save);
    }
    @Override public int getIntrinsicWidth(){return 96;}
    @Override public int getIntrinsicHeight(){return 96;}
    @Override public void setAlpha(int alpha){p.setAlpha(alpha);invalidateSelf();}
    @Override public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);invalidateSelf();}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
