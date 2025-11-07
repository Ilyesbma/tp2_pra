package fr.istic.pra.l3list.util;

import fr.istic.pra.lang.L3Collection;
import fr.istic.pra.lang.L3Iterator;

/**
 * liste en double chainage par references
 */
public class L3List<T> implements L3Collection<T>{

	/**
	 * Premier élément de la liste
	 */
	private Element flag;

	/**
	 * Un élément d'une liste chainé connait sa valeur son voisin de gauche et son
	 * voisin de droite
	 */
	private class Element {
		public T value;
		public Element left, right;
	}

	/**
	 * Iterateur specifique au L3LinkedList
	 */
	private class L3ListIterator implements L3Iterator<T> {
		private Element current;

		/**
		 * Place l'élément courant sur les premier élément a droite du flag,
		 * donc le prmeier élément a avoir une valeur
		 */
		public L3ListIterator() {
            this.current = flag.right;
        }

		/**
		 * passe au pochain élément de la liste
		 */
		 @Override
        public void goForward() {
            if (current != null) current = current.right;
        }


		/**
		 * passe a l'élément précédent de la liste
		 */
		@Override
        public void goBackward() {
            if (current != null) current = current.left;
        }


		/**
		 * place le current sur le premier élement après la sentinelle
		 */
		@Override
        public void restart() {
            this.current = flag.right;
        }


		/**
		 * 
		 * @return true si l'élément courant est le flag, false sinon
		 */
		 @Override
        public boolean isOnFlag() {
            return current == flag;
        }
		/**
		 * enlève un élement de la liste et déplace le curseur vers l'élément suivant
		 */
		@Override
        public void remove() {
            if (current == flag) return; // rien à enlever
            Element toRemove = current;

            current = current.right;

            toRemove.left.right = toRemove.right;
            toRemove.right.left = toRemove.left;

            toRemove.left = toRemove.right = null;
            toRemove.value = null;
        }

		/**
		 * 
		 * @return le valeur de l'élément courant
		 */
		@Override
        public T getValue() {
            return current.value;
        }

		/**
		 * Avance le curseur sur l'élément suivant
		 * 
		 * @return la valeur de l'élément passé
		 */
		 @Override
        public T nextValue() {
            T v = getValue();
            goForward();
            return v;
        }


		/**
		 * Ajoute un élément à gauche de l'élément courant
		 * 
		 * @param var1 élement à ajouter
		 */
		 @Override
        public void addLeft(T v) {
            Element e = new Element();
            e.value = v;
            Element L = current.left;
            e.left = L;
            e.right = current;
            L.right = e;
            current.left = e;
        }


		/**
		 * Ajoute un élément à droite de l'élément courant
		 * 
		 * @param var1 élement à ajouter
		 */
		@Override
        public void addRight(T v) {
            Element e = new Element();
            e.value = v;
            Element R = current.right;
            e.left = current;
            e.right = R;
            current.right = e;
            R.left = e;
        }


		/**
		 * initialise la valeur de l'élement courant
		 * 
		 * @param var1 valeur de l'élément à initialiser
		 */
		  @Override
        public void setValue(T v) {
            current.value = v; // autorisé même pour le flag si on veut lui donner une valeur
        }
    }
	

	/**
	 * Créer une nouvelle L3LinkedList avec uniquement un flag qui a comme left et right lui même
	 */
	public L3List() {
        flag = new Element();
        flag.value = null;
        flag.left = flag;
        flag.right = flag;
    }


	/**
	 * créer un nouvel iterateur sur this
	 * 
	 * @return
	 */
	public L3ListIterator l3Iterator() {
        return new L3ListIterator();
    }

	/**
	 * Vérifie si la liste contient uniquement un flag
	 * 
	 * @return true si il y a seulement le flag
	 */
	 public boolean isEmpty() {
        return flag.right == flag; // donc aussi flag.left == flag
    }

	/**
	 * Déreférence tous les éléments de la liste sauf le flag
	 * Réinitialise tous les itérateurs
	 */
	public void clear() {
        // On casse les liens vers tous les éléments
        Element cur = flag.right;
        while (cur != flag) {
            Element nxt = cur.right;
            cur.left = cur.right = null;
            cur.value = null;
            cur = nxt;
        }
        // Réinitialise le cercle vide
        flag.left = flag.right = flag;
    }
	@Override
    public boolean contains(T value) {
			return false;
    }
	@Override
    public void remove(T value) {

    }

	@Override
    public int size() {
			return -1;
    }
	/**
	 * Ajoute un élement après le flag
	 * 
	 * @param v élément à ajouter
	 */
	 public void addHead(T v) {
        // current = flag ; addRight(v) insère juste après le flag
        L3ListIterator it = l3Iterator();
        it.current = flag; // positionner explicitement
        it.addRight(v);
    }


	/**
	 * Ajoute un élément avant le flag
	 * 
	 * @param v élément à ajouter
	 */
	public void addTail(T v) {
        // current = flag ; addLeft(v) insère juste avant le flag
        L3ListIterator it = l3Iterator();
        it.current = flag; // positionner explicitement
        it.addLeft(v);
    }
	/**
	 * Par contrat avec L3Collection, L3List doit 
	 * avoir un add par défaut
	 */
	@Override
    public void add(T value) {
        this.addTail(value);
    }
	/**
	 * Initialise la valeur du flag
	 * @param v
	 */
	public void setFlag(T v) {
        flag.value = v;
    }


	@Override
	public String toString() {
		String s = "contenu de la liste : \n";
		L3ListIterator p = l3Iterator();
		while (!p.isOnFlag()) {
			s = s + p.getValue().toString() + " ";
			p.goForward();
		}
		return s;
	}
}