
package com.pm.pcmanager.repositorio;

import com.pm.pcmanager.model.Componente;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Source;

public class ComponenteRepositorio {

    private static final String COLLECTION_NAME = "componentes";

    private FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    // Obtener la colección del usuario

    private CollectionReference getCollection(String uid) {

        return db.collection("usuarios")
                .document(uid)
                .collection(COLLECTION_NAME);
    }

    // CREAR COMPONENTE

    public Task<Boolean> crearComponente(
            String uid, Componente componente) {

        DocumentReference documento = getCollection(uid)
                .document(componente.getId());

        return db.runTransaction(transaction -> {

            DocumentSnapshot resultado =
                    transaction.get(documento);

            if (resultado.exists()) {

                return false;
            }

            transaction.set(documento, componente);

            return true;
        });
    }

    // BUSCAR COMPONENTE

    public Task<DocumentSnapshot> buscarComponente(
            String uid, String id) {

        return getCollection(uid)
                .document(id)
                .get(Source.SERVER);
    }

    // ACTUALIZAR COMPONENTE

    public Task<Void> actualizarComponente(
            String uid, Componente componente) {

        return getCollection(uid)
                .document(componente.getId())
                .update(
                        "nombre", componente.getNombre(),
                        "categoria", componente.getCategoria(),
                        "marca", componente.getMarca(),
                        "precio", componente.getPrecio(),
                        "estado", componente.getEstado()
                );
    }

    // ELIMINAR COMPONENTE

    public Task<Boolean> eliminarComponente(
            String uid, String id) {

        DocumentReference documento =
                getCollection(uid).document(id);

        return db.runTransaction(transaction -> {

            DocumentSnapshot resultado =
                    transaction.get(documento);

            if (!resultado.exists()) {

                return false;
            }

            transaction.delete(documento);

            return true;
        });
    }

    // LISTAR TODOS LOS COMPONENTES

    public Task<QuerySnapshot> listarComponentes(String uid) {

        return getCollection(uid)
                .get(Source.SERVER);
    }
}
