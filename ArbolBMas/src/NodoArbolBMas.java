import java.util.ArrayList;
import java.util.List;

public class NodoArbolBMas {

    // Atributos
    private boolean esHoja;                      // Indica si el nodo es una hoja o nodo interno
    private List<Integer> listaClaves;           // Lista de claves del nodo
    private List<String> listaValores;           // Lista de valores (solo para hojas, null en nodos internos)
    private List<NodoArbolBMas> listaHijos;      // Lista de hijos (vacia en hojas)
    private NodoArbolBMas siguienteHoja;         // Enlace a la siguiente hoja (null en nodos internos)

    // Constructor
    // Inicializa un nodo vacio con las listas necesarias segun sea hoja o no
    public NodoArbolBMas(boolean esHoja) {
        this.esHoja = esHoja;
        this.listaClaves = new ArrayList<>();
        this.listaHijos = new ArrayList<>();
        
        // Solo las hojas tienen valores y enlace a siguiente hoja
        if (esHoja) {
            this.listaValores = new ArrayList<>();
            this.siguienteHoja = null;
        } else {
            this.listaValores = null;  // Nodos internos no tienen valores
            this.siguienteHoja = null;
        }
    }

    // Getters
    public boolean esHoja() {
        return esHoja;
    }

    public List<Integer> getListaClaves() {
        return listaClaves;
    }

    public List<String> getListaValores() {
        return listaValores;
    }

    public List<NodoArbolBMas> getListaHijos() {
        return listaHijos;
    }

    public NodoArbolBMas getSiguienteHoja() {
        return siguienteHoja;
    }

    // Setters
    public void setListaClaves(List<Integer> listaClaves) {
        this.listaClaves = listaClaves;
    }

    public void setListaValores(List<String> listaValores) {
        this.listaValores = listaValores;
    }

    public void setListaHijos(List<NodoArbolBMas> listaHijos) {
        this.listaHijos = listaHijos;
    }

    public void setSiguienteHoja(NodoArbolBMas siguienteHoja) {
        this.siguienteHoja = siguienteHoja;
    }

    // Metodo para insertar una clave (y valor si es hoja) en el nodo
    // Mantiene el orden de las claves de menor a mayor
    public void insertarClave(int clave, String valor) {
        int posicion = 0;
        
        // Buscar la posicion correcta para insertar manteniendo el orden
        while (posicion < listaClaves.size() && clave > listaClaves.get(posicion)) {
            posicion++;
        }
        
        // Insertar la clave en la posicion encontrada
        listaClaves.add(posicion, clave);
        
        // Si es hoja, tambien insertar el valor en la misma posicion
        if (esHoja && listaValores != null) {
            listaValores.add(posicion, valor);
        }
    }

    // Metodo para dividir un nodo cuando esta lleno
    // Retorna un objeto que contiene: el nuevo nodo creado y la clave que debe subir al padre
    public ResultadoDivision dividir(int orden) {
        int mitad = orden / 2;  // Calcular el punto medio para la division
        
        // Crear nuevo nodo del mismo tipo (hoja o interno)
        NodoArbolBMas nuevoNodo = new NodoArbolBMas(this.esHoja);
        int claveSube;  // La clave que subira al nodo padre
        
        if (this.esHoja) {
            // === DIVISION DE NODO HOJA ===
            // En un arbol B+, las hojas contienen todos los datos
            // Al dividir, la primera clave del nuevo nodo sube al padre (pero se mantiene en la hoja)
            
            // El nuevo nodo recibe la mitad derecha de las claves y valores
            nuevoNodo.setListaClaves(new ArrayList<>(this.listaClaves.subList(mitad, this.listaClaves.size())));
            nuevoNodo.setListaValores(new ArrayList<>(this.listaValores.subList(mitad, this.listaValores.size())));
            
            // La clave que sube es la primera del nuevo nodo (pero NO se elimina de la hoja)
            claveSube = nuevoNodo.getListaClaves().get(0);
            
            // Este nodo se queda con la mitad izquierda
            this.listaClaves = new ArrayList<>(this.listaClaves.subList(0, mitad));
            this.listaValores = new ArrayList<>(this.listaValores.subList(0, mitad));
            
            // === ENLAZAR HOJAS ===
            // Las hojas se enlazan para permitir recorridos secuenciales eficientes
            nuevoNodo.setSiguienteHoja(this.siguienteHoja);  // El nuevo nodo apunta a donde apuntaba este
            this.siguienteHoja = nuevoNodo;                   // Este nodo ahora apunta al nuevo nodo
            
        } else {
            // === DIVISION DE NODO INTERNO ===
            // En nodos internos, la clave del medio sube al padre y NO queda en ningun hijo
            
            // Guardar la clave que subira ANTES de modificar las listas
            claveSube = this.listaClaves.get(mitad);
            
            // El nuevo nodo recibe la mitad derecha (despues de la clave que sube)
            nuevoNodo.setListaClaves(new ArrayList<>(this.listaClaves.subList(mitad + 1, this.listaClaves.size())));
            
            // Mover los hijos correspondientes al nuevo nodo
            // Los hijos van desde mitad+1 hasta el final
            nuevoNodo.setListaHijos(new ArrayList<>(this.listaHijos.subList(mitad + 1, this.listaHijos.size())));
            
            // Este nodo se queda con la mitad izquierda (antes de la clave que sube)
            this.listaClaves = new ArrayList<>(this.listaClaves.subList(0, mitad));
            this.listaHijos = new ArrayList<>(this.listaHijos.subList(0, mitad + 1));
        }
        
        // Retornar el resultado de la division
        return new ResultadoDivision(nuevoNodo, claveSube);
    }
    
    // Clase interna para retornar el resultado de la division
    // Contiene el nuevo nodo creado y la clave que debe subir al padre
    public static class ResultadoDivision {
        public NodoArbolBMas nuevoNodo;
        public int claveSube;
        
        public ResultadoDivision(NodoArbolBMas nuevoNodo, int claveSube) {
            this.nuevoNodo = nuevoNodo;
            this.claveSube = claveSube;
        }
    }

    // Metodo auxiliar para verificar si el nodo esta lleno
    public boolean estaLleno(int orden) {
        return listaClaves.size() >= orden - 1;
    }
}
