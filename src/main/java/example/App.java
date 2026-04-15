package example;

import model.Categorie;
import model.Produit;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import java.math.BigDecimal;
import java.util.List;

public class App {
    public static void main(String[] args) {
        // Création de l'EntityManagerFactory
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("hibernate-demo");
        
        // Insertion de produits
        insererProduits(emf);
        
        // Lecture des produits
        lireProduits(emf);
        
        
        // Mise à jour du prix du produit ID=1
        mettreAJourPrix(emf, 1L, new BigDecimal("849.99"));
 
        // Lecture après mise à jour
        System.out.println("\n=== Après mise à jour ===");
        lireProduits(emf);
        
        // Fermeture de l'EntityManagerFactory
        emf.close();
    }
 // -----------------------------------------------------------------------
    // Insertion des catégories
    // -----------------------------------------------------------------------
    private static void insererCategories(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
 
            Categorie c1 = new Categorie("Informatique", "Ordinateurs et accessoires");
            Categorie c2 = new Categorie("Téléphonie",   "Smartphones et tablettes");
 
            em.persist(c1);
            em.persist(c2);
 
            em.getTransaction().commit();
            System.out.println("Catégories insérées avec succès !");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
 
    // -----------------------------------------------------------------------
    // Insertion des produits avec leur catégorie associée
    // -----------------------------------------------------------------------
    private static void insererProduits(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            
            // Création de quelques produits
            Produit p1 = new Produit("Laptop", new BigDecimal("999.99"));
            Produit p2 = new Produit("Smartphone", new BigDecimal("499.99"));
            Produit p3 = new Produit("Tablette", new BigDecimal("299.99"));
            
            // Persistance des produits
            em.persist(p1);
            em.persist(p2);
            em.persist(p3);
            
            em.getTransaction().commit();
            System.out.println("Produits insérés avec succès !");
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
    
    private static void lireProduits(EntityManagerFactory emf) {
        EntityManager em = emf.createEntityManager();
        try {
            // Requête JPQL pour récupérer tous les produits
            List<Produit> produits = em.createQuery("SELECT p FROM Produit p", Produit.class)
                                      .getResultList();
            
            System.out.println("\nListe des produits :");
            for (Produit produit : produits) {
                System.out.println(produit);
            }
            
            // Recherche d'un produit par ID
            System.out.println("\nRecherche du produit avec ID=2 :");
            Produit produit = em.find(Produit.class, 2L);
            if (produit != null) {
                System.out.println(produit);
            } else {
                System.out.println("Produit non trouvé");
            }
        } finally {
            em.close();
        }
    }
        private static void mettreAJourPrix(EntityManagerFactory emf, Long id, BigDecimal nouveauPrix) {
            EntityManager em = emf.createEntityManager();
            try {
                em.getTransaction().begin();
     
                // 1. Charger le produit — il est maintenant "managed" (géré par JPA)
                Produit produit = em.find(Produit.class, id);
     
                if (produit != null) {
                    BigDecimal ancienPrix = produit.getPrix();
     
                    // 2. Modifier le champ — Hibernate détecte le changement (dirty checking)
                    //    et génère automatiquement un UPDATE à la fin de la transaction
                    produit.setPrix(nouveauPrix);
     
                    em.getTransaction().commit();
                    System.out.println("\nMise à jour réussie — Produit ID=" + id
                            + " | Ancien prix : " + ancienPrix
                            + " → Nouveau prix : " + nouveauPrix);
                } else {
                    em.getTransaction().rollback();
                    System.out.println("\nProduit ID=" + id + " introuvable. Mise à jour annulée.");
                }
     
            } catch (Exception e) {
                if (em.getTransaction().isActive()) {
                    em.getTransaction().rollback();
                }
                e.printStackTrace();
            } finally {
                em.close();
            }
        }
private static void supprimerProduit(EntityManagerFactory emf, Long id) {
    EntityManager em = emf.createEntityManager();
    try {
        em.getTransaction().begin();

        // 1. Charger le produit — il doit être "managed" pour pouvoir être supprimé
        Produit produit = em.find(Produit.class, id);

        if (produit != null) {
            String nomProduit = produit.getNom();

            // 2. Supprimer l'entité managée — Hibernate génère un DELETE à la fin de la transaction
            em.remove(produit);

            em.getTransaction().commit();
            System.out.println("\nSuppression réussie — Produit ID=" + id
                    + " (\"" + nomProduit + "\") supprimé de la base.");
        } else {
            em.getTransaction().rollback();
            System.out.println("\nProduit ID=" + id + " introuvable. Suppression annulée.");
        }

    } catch (Exception e) {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        e.printStackTrace();
    } finally {
        em.close();
    }
}

// -----------------------------------------------------------------------
// Lecture des produits d'une catégorie donnée
// -----------------------------------------------------------------------
private static void lireProduitsParCategorie(EntityManagerFactory emf, Long categorieId) {
    EntityManager em = emf.createEntityManager();
    try {
        Categorie categorie = em.find(Categorie.class, categorieId);
        if (categorie == null) {
            System.out.println("\nCatégorie ID=" + categorieId + " introuvable.");
            return;
        }

        List<Produit> produits = em
                .createQuery(
                    "SELECT p FROM Produit p WHERE p.categorie.id = :catId",
                    Produit.class)
                .setParameter("catId", categorieId)
                .getResultList();

        System.out.println("\nProduits de la catégorie \"" + categorie.getNom() + "\" :");
        for (Produit p : produits) {
            System.out.println("  " + p);
        }
    } finally {
        em.close();
    }
}

}

