/* SPDX-License-Identifier: GPL-3.0-only */
package app.hushgram.extension.instagram.reels;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static app.hushgram.extension.instagram.reels.ProfilePage460.Next.*;

/** Model the registered UI callback and its owner separately from the Android grid tests. */
public class UltimatePagingTest {
    static class Tab { Grid A01=new Grid(); Adapter A08=new Adapter(); Fetcher A09=new Fetcher(); }
    static class Grid { Object A0G; List<Object> A0R=new ArrayList<>(); }
    static class Adapter { Object A0H=new Object(); List<Object> A0U=new ArrayList<>(); }
    static class Fetcher { State A07=new State(); }
    static class State {
        boolean available=true,ready=true;
        boolean A08(){return available;}
        boolean A09(){return available && ready;}
    }
    static class Item { String A05; Clip A03=new Clip(); Item(String id){A05=id;} }
    static class Clip { Object A0h=null; }
    static class Listener { Handler A08=new Handler(); Action A0C=new Action(this); }
    static class Handler { int $t=1; Tab A00; }
    static class Action implements Runnable {
        Listener A00; int calls;
        Action(Listener l){A00=l;}
        @Override public void run(){calls++;}
    }
    static String type(Object o){
        if(o instanceof Tab)return "X.091H";
        if(o instanceof Adapter)return "X.09DC";
        if(o instanceof Fetcher)return "X.099t";
        if(o instanceof State)return "X.0AVL";
        if(o instanceof Item)return "X.09M6";
        if(o instanceof Clip)return "X.05e1";
        if(o instanceof Listener)return "X.0ASd";
        if(o instanceof Handler)return "X.0CUd";
        if(o instanceof Action)return "X.0ASe";
        return "";
    }
    static ProfilePage460 page(Tab tab,Listener listener)throws Exception{
        tab.A01.A0G=tab.A08.A0H;
        listener.A08.A00=tab;
        tab.A01.A0R.add(listener);
        return new ProfilePage460(tab,tab.A01,UltimatePagingTest::type);
    }
    @Test public void hostControlsPaginationAndOnlyOneMatchingCallbackCanRun()throws Exception{
        Tab tab=new Tab();Listener l=new Listener();
        ProfilePage460 p=page(tab,l);
        assertTrue(p.bound());
        tab.A09.A07.ready=false;
        assertEquals(WAITING,p.next());
        tab.A09.A07.available=false;
        assertEquals(END,p.next());
        assertEquals(0,l.A0C.calls);
        tab.A09.A07.ready=true;tab.A09.A07.available=true;
        assertEquals(REQUESTED,p.next());assertEquals(1,l.A0C.calls);
        tab.A01.A0R.add(l);
        assertEquals(UNAVAILABLE,p.next());
        tab.A01.A0R.remove(l);
        l.A08.$t=2;assertEquals(UNAVAILABLE,p.next());
        l.A08.$t=1;l.A08.A00=new Tab();assertEquals(UNAVAILABLE,p.next());
        l.A08.A00=tab;l.A0C.A00=new Listener();assertEquals(UNAVAILABLE,p.next());
        l.A0C.A00=l;tab.A09=new Fetcher();
        assertFalse(p.bound());assertEquals(UNAVAILABLE,p.next());assertEquals(1,l.A0C.calls);
    }
    @Test public void onlyGridMediaFromTheCurrentAdapterCanBeDisplayed()throws Exception{
        Tab tab=new Tab();ProfilePage460 p=page(tab,new Listener());
        tab.A08.A0U.add(new Item("3812740035123341123_99"));
        tab.A08.A0U.add(new Item("unavailable"));
        tab.A08.A0U.add("footer");
        List<?> before=p.rows();tab.A08.A0U.clear();
        assertEquals(3,before.size());assertTrue(p.rows().isEmpty());
        List<ProfileRows.Item> valid=p.extract(before);
        assertEquals(1,valid.size());assertEquals("3812740035123341123_99",valid.get(0).id);
        tab.A01.A0G=new Object();assertFalse(p.bound());assertEquals(UNAVAILABLE,p.next());
    }
}
