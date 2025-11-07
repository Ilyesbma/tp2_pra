package fr.istic.pra.l3list;

import java.util.Arrays;
import fr.istic.pra.lang.L3Collection;

public class SmallSet implements L3Collection<Integer> {

    public static final int SET_SIZE = 256;

    private boolean[] tab = new boolean[SET_SIZE];

    public SmallSet() {
    }

    public SmallSet(boolean[] array) {
        if (array == null) {
            this.tab = new boolean[SET_SIZE];
        } else {
            this.tab = new boolean[SET_SIZE];
            int n = Math.min(SET_SIZE, array.length);
            for (int i = 0; i < n; i++) {
                this.tab[i] = array[i];
            }
        }
    }

    public SmallSet(SmallSet set) {
        if (set == null) {
            this.tab = new boolean[SET_SIZE];
        } else {
            this.tab = Arrays.copyOf(set.tab, SET_SIZE);
        }
    }

    /** @return le nombre d'éléments présents. */
    @Override
    public int size() {
        int c = 0;
        for (boolean b : tab) if (b) c++;
        return c;
    }

    @Override
    public boolean contains(Integer x) {
        return inRange(x) && tab[x];
    }

    @Override
    public boolean isEmpty() {
        for (boolean b : tab) if (b) return false;
        return true;
    }

    /**
     * Ajoute x à l’ensemble (sans effet hors bornes).
     * @pre 0 <= x <= 255
     */
    @Override
    public void add(Integer x) {
        if (inRange(x)) tab[x] = true;
    }

    /**
     * Retire x de l’ensemble (sans effet hors bornes).
     * @pre 0 <= x <= 255
     */
    @Override
    public void remove(Integer x) {
        if (inRange(x)) tab[x] = false;
    }

    /**
     * Ajoute toutes les valeurs de [deb..fin].
     * @pre 0 <= deb <= fin <= 255 (on clippe si besoin)
     */
    public void addInterval(int deb, int fin) {
        if (deb > fin) return;
        deb = Math.max(0, deb);
        fin = Math.min(SET_SIZE - 1, fin);
        for (int i = deb; i <= fin; i++) tab[i] = true;
    }

    /**
     * Retire toutes les valeurs de [deb..fin].
     * @pre 0 <= deb <= fin <= 255 (on clippe si besoin)
     */
    public void removeInterval(int deb, int fin) {
        if (deb > fin) return;
        deb = Math.max(0, deb);
        fin = Math.min(SET_SIZE - 1, fin);
        for (int i = deb; i <= fin; i++) tab[i] = false;
    }

    /**
     * this ← this ∪ set2
     */
    @Override
    public void union(L3Collection<Integer> set2) {
        if (set2 == null) return;
        if (set2 instanceof SmallSet) {
            boolean[] o = ((SmallSet) set2).tab;
            for (int i = 0; i < SET_SIZE; i++) tab[i] = tab[i] | o[i];
        } else {
            // fallback générique
            for (int i = 0; i < SET_SIZE; i++) if (set2.contains(i)) tab[i] = true;
        }
    }

    /**
     * this ← this ∩ set2
     */
    @Override
    public void intersection(L3Collection<Integer> set2) {
        if (set2 == null) { clear(); return; }
        if (set2 instanceof SmallSet) {
            boolean[] o = ((SmallSet) set2).tab;
            for (int i = 0; i < SET_SIZE; i++) tab[i] = tab[i] & o[i];
        } else {
            for (int i = 0; i < SET_SIZE; i++) tab[i] = tab[i] && set2.contains(i);
        }
    }

    /**
     * this ← this \ set2
     */
    @Override
    public void difference(L3Collection<Integer> set2) {
        if (set2 == null) return;
        if (set2 instanceof SmallSet) {
            boolean[] o = ((SmallSet) set2).tab;
            for (int i = 0; i < SET_SIZE; i++) if (o[i]) tab[i] = false;
        } else {
            for (int i = 0; i < SET_SIZE; i++) if (set2.contains(i)) tab[i] = false;
        }
    }

    /**
     * this ← (this \ set2) ∪ (set2 \ this)  (XOR)
     */
    @Override
    public void symmetricDifference(L3Collection<Integer> set2) {
        if (set2 == null) return;
        if (set2 instanceof SmallSet) {
            boolean[] o = ((SmallSet) set2).tab;
            for (int i = 0; i < SET_SIZE; i++) tab[i] = tab[i] ^ o[i];
        } else {
            // fallback générique : XOR = (a && !b) || (!a && b)
            for (int i = 0; i < SET_SIZE; i++) {
                boolean a = tab[i];
                boolean b = set2.contains(i);
                tab[i] = (a && !b) || (!a && b);
            }
        }
    }

    /** this ← complément (inversion des bits 0..255). */
    public void complement() {
        for (int i = 0; i < SET_SIZE; i++) tab[i] = !tab[i];
    }

    /** this ← ∅ */
    @Override
    public void clear() {
        Arrays.fill(tab, false);
    }

    /**
     * @return true si this ⊆ set2
     */
    @Override
    public boolean isIncludedIn(L3Collection<Integer> set2) {
        if (set2 == null) return false;
        for (int i = 0; i < SET_SIZE; i++) {
            if (tab[i] && !set2.contains(i)) return false;
        }
        return true;
    }

    /** utilitaire bornes. */
    private static boolean inRange(Integer x) {
        return x != null && x >= 0 && x < SET_SIZE;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof SmallSet)) return false;
        SmallSet other = (SmallSet) obj;
        return Arrays.equals(this.tab, other.tab);
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < SET_SIZE; ++i) if (tab[i]) result.append(i).append(" ");
        return result.toString();
    }
}
