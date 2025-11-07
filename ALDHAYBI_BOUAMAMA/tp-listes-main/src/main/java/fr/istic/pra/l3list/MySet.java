package fr.istic.pra.l3list;

import fr.istic.pra.l3list.util.L3List; // a décommenter en partie 3.2
import fr.istic.pra.lang.L3Collection; // a commenté en partie 3.2
import fr.istic.pra.lang.L3Iterator; // a commenté en partie 3.3
import fr.istic.pra.l3list.SmallSet; // a commenté en partie 3.2
import fr.istic.pra.l3list.SubSet;
//import fr.istic.pra.list.util.L3List;

public class MySet extends L3List<SubSet> {

    /**
     * Borne superieure pour les rangs des sous-ensembles.
     */
    public static final int MAX_RANG = Integer.MAX_VALUE / SmallSet.SET_SIZE;
    public L3Iterator<SubSet> it;

    /**
     * Créer un MySet comme étant une liste chainé avec un Subset qui sert de
     * flag.
     */
    public MySet() {
        super();
        super.setFlag(new SubSet(MAX_RANG, new SmallSet()));
        this.it = super.l3Iterator();
    }

    // -------------------------------------------------------------------------- //
    // --------------- Appartenance, Ajout, Suppression, Cardinal --------------- //
    // -------------------------------------------------------------------------- //
    /**
     * @param value valeur à tester
     * @return true si valeur appartient à l'ensemble, false sinon
     */
    public boolean contains(int value) {
        // range existe si rang existe on cherche dans le sous ensemble si la valeur
        // existe

        return this.contains(new SubSet(value / SmallSet.SET_SIZE, new SmallSet()))
                && it.getValue().getSet().contains(value % SmallSet.SET_SIZE);
    }

    /**
     * Vérifie si un SubSet avec un rang specifique existe
     *
     * @return true si un subset avec ce rang existe peut importe le contenu de
     *         son SmallSet
     */
    @Override
    public boolean contains(SubSet set) {
        it.restart();
        while (it.getValue().getRank() < set.getRank()) {
            it.goForward();
        }
        return it.getValue().getRank() == set.getRank();
    }

    /**
     * Ajouter element à this,
     *
     * @param value valuer à ajouter.
     */
    public void add(int value) {
        int rank = value / SmallSet.SET_SIZE;
        int mod = value % SmallSet.SET_SIZE;
        if (this.contains(new SubSet(rank, new SmallSet()))) {
            it.getValue().getSet().add(mod);
        } else {
            SmallSet ss = new SmallSet();
            ss.add(mod);
            this.add(new SubSet(rank, ss));
        }
    }

    /**
     * Ajoute un SubSet au bon endroit dans le MySet
     */
    @Override
    public void add(SubSet subset) {
        it.addLeft(subset);
    }

    /**
     * Supprimer element de this.
     *
     * @param element valeur à supprimer
     */
    public void remove(int value) {
        int mod = value % SmallSet.SET_SIZE;
        if (contains(value)) {
            SmallSet ss = it.getValue().getSet();
            ss.remove(mod);
            if (ss.isEmpty()) {
                it.remove();
            }
        }
    }

    @Override
    public void remove(SubSet subset) {
        this.it.remove();
    }

    /**
     * @return nombre de valeur dans l'ensemble this
     */
    @Override
    public int size() {
        int res = 0;
        it.restart();
        while (!it.isOnFlag()) {
            SmallSet ss = it.getValue().getSet();
            for (int i = 0; i < SmallSet.SET_SIZE; i++) {
                if (ss.contains(i)) {
                    res++;
                }
            }
            it.goForward();
        }
        return res;
    }

    /**
     * @param set2 deuxième ensemble
     * @return true si this est inclus dans set2, false sinon
     */
    @Override
    public boolean isIncludedIn(L3Collection<SubSet> set2) {
        it.restart();
        while (!it.isOnFlag()) {
            SubSet current = it.getValue();
            SmallSet ss = current.getSet();
            int rank = current.getRank();
            if (!set2.contains(new SubSet(rank, new SmallSet()))) {
                return false;
            }
            L3Iterator<SubSet> it2 = ((L3List<SubSet>) set2).l3Iterator();
            while (it2.getValue().getRank() < rank) {
                it2.goForward();
            }
            SubSet inSet2 = it2.getValue();
            for (int i = 0; i < SmallSet.SET_SIZE; i++) {
                if (ss.contains(i) && !inSet2.getSet().contains(i)) {
                    return false;
                }
            }
            it.goForward();
        }
        return true;
    }

    // -------------------------------------------------------------------------- //
    // ------------------------ Difference, Intersection ------------------------ //
    // -------------------------------------------------------------------------- //
    /**
     * This devient la différence de this et set2.
     *
     * @param otherSet deuxième ensemble
     */
    @Override
    public void difference(L3Collection<SubSet> otherSet) {
        it.restart();
        if (otherSet == this) {
            this.clear();
            return;
        }
        L3Iterator<SubSet> it2 = ((L3List<SubSet>) otherSet).l3Iterator();
        while (!it.isOnFlag() && !it2.isOnFlag()) {
            int r1 = it.getValue().getRank();
            int r2 = it2.getValue().getRank();
            if (r1 < r2) {
                it.goForward();
            } else if (r1 > r2) {
                it2.goForward();
            } else {
                SmallSet ss = it.getValue().getSet();
                SmallSet os = it2.getValue().getSet();
                ss.difference(os);
                if (ss.isEmpty()) {
                    it.remove();
                } else {
                    it.goForward();
                }
                it2.goForward();
            }
        }
    }

    /**
     * This devient l'intersection de this et set2.
     *
     * @param otherSet deuxième ensemble
     */
    @Override
    public void intersection(L3Collection<SubSet> otherSet) {
        // A ∩ A = A : rien à faire, et ça évite 2 itérateurs sur la même liste
        if (otherSet == this)
            return;

        it.restart();
        L3Iterator<SubSet> it2 = ((L3List<SubSet>) otherSet).l3Iterator();

        while (!it.isOnFlag() && !it2.isOnFlag()) {
            int r1 = it.getValue().getRank();
            int r2 = it2.getValue().getRank();

            if (r1 < r2) {
                it.remove(); 
            } else if (r1 > r2) {
                it2.goForward();
            } else {
                SmallSet ss = it.getValue().getSet();
                SmallSet os = it2.getValue().getSet();
                ss.intersection(os);

                if (ss.isEmpty()) {
                    it.remove(); 
                } else {
                    it.goForward(); 
                }
                it2.goForward(); 
            }
        }
        while (!it.isOnFlag()) {
            it.remove();
        }
    }

    // -------------------------------------------------------------------------- //
    // --------------------------- Affichage ----------------------------------- //
    // -------------------------------------------------------------------------- //
    /**
     * @return l'ensemble this sous forme de chaîne de caractères.
     */
    @Override
    public String toString() {
        if (this.isEmpty()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        int count = 0;
        it.restart();
        while (!it.isOnFlag()) {
            result.append(formatSubSet(it.getValue(), count));
            it.goForward();
        }
        return result.toString();
    }

    private String formatSubSet(SubSet subSet, int count) {
        StringBuilder result = new StringBuilder();
        int startValue = subSet.getRank() * 256;
        for (int i = 0; i < 256; ++i) {
            if (subSet.getSet().contains(i)) {
                StringBuilder number = new StringBuilder(String.valueOf(startValue + i));
                int numberLength = number.length();
                for (int j = 6; j > numberLength; --j) {
                    number.append(" ");
                }
                result.append(number);
                count++;
                if (count == 10) {
                    result.append("\n");
                    count = 0;
                }
            }
        }
        return result.toString();
    }
}
