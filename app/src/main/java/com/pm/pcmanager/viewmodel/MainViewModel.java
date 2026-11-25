
package com.pm.pcmanager.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;

import com.pm.pcmanager.model.Componente;
import com.pm.pcmanager.repositorio.ComponenteRepositorio;

import java.util.ArrayList;

public class MainViewModel extends ViewModel {

    private ComponenteRepositorio repositorio =
            new ComponenteRepositorio();

    private FirebaseAuth auth =
            FirebaseAuth.getInstance();

    private MutableLiveData<Componente> componenteEncontrado =
            new MutableLiveData<>();

    private MutableLiveData<ArrayList<Componente>> listaComponentes =
            new MutableLiveData<>();

    private MutableLiveData<String> mensaje =
            new MutableLiveData<>();

    private MutableLiveData<Boolean> ocupado =
            new MutableLiveData<>(false);

    // Obtener los datos

    public LiveData<Componente> getComponenteEncontrado() {
        return componenteEncontrado;
    }

    public LiveData<ArrayList<Componente>> getListaComponentes() {
        return listaComponentes;
    }

    public LiveData<String> getMensaje() {
        return mensaje;
    }

    public LiveData<Boolean> getOcupado() {
        return ocupado;
    }

    public void limpiarMensaje() {
        mensaje.setValue(null);
    }

    // Obtener UID

    private String obtenerUid() {

        FirebaseUser usuario = auth.getCurrentUser();

        if (usuario == null) {

            mensaje.setValue("Debe iniciar sesión");

            return null;
        }

        return usuario.getUid();
    }

    // GUARDAR

    public void guardarComponente(
            String id, String nombre,
            String categoria, String marca,
            String precio, String estado) {

        Componente componente = validarDatos(
                id, nombre, categoria,
                marca, precio, estado
        );

        if (componente == null) {
            return;
        }

        String uid = obtenerUid();

        if (uid == null) {
            return;
        }

        ocupado.setValue(true);

        repositorio.crearComponente(uid, componente)
                .addOnSuccessListener(creado -> {

                    ocupado.setValue(false);

                    if (creado) {

                        mensaje.setValue(
                                "Componente guardado correctamente"
                        );

                    } else {

                        mensaje.setValue(
                                "El identificador ya existe"
                        );
                    }
                })
                .addOnFailureListener(e -> mostrarError(e));
    }

    // BUSCAR

    public void buscarComponente(String id) {

        if (!validarId(id)) {
            return;
        }

        String uid = obtenerUid();

        if (uid == null) {
            return;
        }

        ocupado.setValue(true);

        repositorio.buscarComponente(uid, id)
                .addOnSuccessListener(documento -> {

                    ocupado.setValue(false);

                    if (documento.exists()) {

                        Componente componente =
                                documento.toObject(Componente.class);

                        componenteEncontrado.setValue(componente);

                        mensaje.setValue("Componente encontrado");

                    } else {

                        componenteEncontrado.setValue(null);

                        mensaje.setValue("Componente no encontrado");
                    }
                })
                .addOnFailureListener(e -> mostrarError(e));
    }

    // ACTUALIZAR

    public void actualizarComponente(
            String id, String nombre,
            String categoria, String marca,
            String precio, String estado) {

        Componente componente = validarDatos(
                id, nombre, categoria,
                marca, precio, estado
        );

        if (componente == null) {
            return;
        }

        String uid = obtenerUid();

        if (uid == null) {
            return;
        }

        ocupado.setValue(true);

        repositorio.actualizarComponente(uid, componente)
                .addOnSuccessListener(unused -> {

                    ocupado.setValue(false);

                    mensaje.setValue(
                            "Componente actualizado correctamente"
                    );
                })
                .addOnFailureListener(e -> mostrarError(e));
    }

    // ELIMINAR

    public void eliminarComponente(String id) {

        if (!validarId(id)) {
            return;
        }

        String uid = obtenerUid();

        if (uid == null) {
            return;
        }

        ocupado.setValue(true);

        repositorio.eliminarComponente(uid, id)
                .addOnSuccessListener(eliminado -> {

                    ocupado.setValue(false);

                    if (eliminado) {

                        componenteEncontrado.setValue(null);

                        mensaje.setValue(
                                "Componente eliminado correctamente"
                        );

                    } else {

                        mensaje.setValue(
                                "El componente no existe"
                        );
                    }
                })
                .addOnFailureListener(e -> mostrarError(e));
    }

    // LISTAR

    public void listarComponentes() {

        String uid = obtenerUid();

        if (uid == null) {
            return;
        }

        repositorio.listarComponentes(uid)
                .addOnSuccessListener(documentos -> {

                    ArrayList<Componente> lista =
                            new ArrayList<>();

                    for (DocumentSnapshot documento :
                            documentos.getDocuments()) {

                        Componente componente =
                                documento.toObject(Componente.class);

                        if (componente != null) {

                            lista.add(componente);
                        }
                    }

                    listaComponentes.setValue(lista);

                })
                .addOnFailureListener(e -> {

                    listaComponentes.setValue(new ArrayList<>());

                    mostrarError(e);
                });
    }

    // VALIDAR IDENTIFICADOR

    private boolean validarId(String id) {

        if (id.isEmpty()) {

            mensaje.setValue("Ingrese un identificador");

            return false;
        }

        if (!id.matches("[a-zA-Z0-9_-]{1,40}")
                || (id.startsWith("__") && id.endsWith("__"))) {

            mensaje.setValue("Ingrese un identificador válido");

            return false;
        }

        return true;
    }

    // VALIDAR DATOS

    private Componente validarDatos(
            String id, String nombre,
            String categoria, String marca,
            String precio, String estado) {

        if (!validarId(id)) {
            return null;
        }

        if (nombre.isEmpty() || categoria.isEmpty()
                || marca.isEmpty() || precio.isEmpty()) {

            mensaje.setValue("Complete todos los campos");

            return null;
        }

        long valor;

        try {

            valor = Long.parseLong(precio);

        } catch (NumberFormatException e) {

            mensaje.setValue("Ingrese un precio válido");

            return null;
        }

        if (valor < 0) {

            mensaje.setValue("El precio no puede ser negativo");

            return null;
        }

        if (valor > 999999999L) {

            mensaje.setValue("El precio ingresado es demasiado alto");

            return null;
        }

        if (!estado.equals("Comprado")
                && !estado.equals("Pendiente")) {

            mensaje.setValue("Seleccione un estado");

            return null;
        }

        return new Componente(
                id,
                nombre,
                categoria,
                marca,
                valor,
                estado
        );
    }

    // MOSTRAR ERRORES

    private void mostrarError(Exception e) {

        ocupado.setValue(false);

        mensaje.setValue("Error: " + e.getMessage());
    }
}
