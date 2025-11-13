import java.util.ArrayList;
import java.util.List;

public class ArbolBMas {

    // Atributos
    private final int orden;           // Orden del arbol (maximo de claves por nodo = orden - 1)
    private NodoArbolBMas raiz;        // Nodo raiz del arbol

    // Constructor
    // Inicializa el arbol con un orden especifico y una raiz vacia que es hoja
    public ArbolBMas(int orden) {
        if (orden < 3) {
            throw new IllegalArgumentException("El orden del arbol debe ser al menos 3");
        }
        this.orden = orden;
        this.raiz = new NodoArbolBMas(true);  // Inicialmente la raiz es una hoja
    }

    // ===================================================================
    // METODO PUBLICO: INSERTAR
    // ===================================================================
    // Este es el metodo principal para insertar elementos en el arbol B+
    // 
    // Funcionamiento:
    // 1. Si la raiz esta llena, primero la dividimos creando una nueva raiz
    // 2. Luego insertamos la clave en el nodo apropiado
    // 3. Durante la insercion, si encontramos nodos llenos, los dividimos
    //
    // Parametros:
    //   - clave: el numero entero que identifica el elemento
    //   - valor: el dato asociado a esa clave (solo se guarda en hojas)
    // ===================================================================
    public void insertar(int clave, String valor) {
        NodoArbolBMas raizActual = this.raiz;
        
        // === CASO ESPECIAL: RAIZ LLENA ===
        // Si la raiz esta llena, debemos crear una nueva raiz antes de insertar
        // Esto es necesario porque la raiz no tiene padre al que pueda subir una clave
        if (raizActual.estaLleno(orden)) {
            // Crear nueva raiz como nodo interno (no es hoja)
            NodoArbolBMas nuevaRaiz = new NodoArbolBMas(false);
            
            // La raiz actual se convierte en el primer hijo de la nueva raiz
            nuevaRaiz.getListaHijos().add(raizActual);
            
            // Dividir la raiz actual (que ahora es hijo de nuevaRaiz)
            dividirHijo(nuevaRaiz, 0, raizActual);
            
            // Actualizar la raiz del arbol
            this.raiz = nuevaRaiz;
            
            // Ahora insertar en la nueva estructura
            insertarEnNodoNoLleno(nuevaRaiz, clave, valor);
        } else {
            // === CASO NORMAL: RAIZ NO LLENA ===
            // Si la raiz no esta llena, insertar directamente
            insertarEnNodoNoLleno(raizActual, clave, valor);
        }
    }

    // ===================================================================
    // METODO PRIVADO: INSERTAR EN NODO NO LLENO
    // ===================================================================
    // Este metodo navega recursivamente por el arbol hasta encontrar
    // la hoja correcta donde insertar la clave y valor
    //
    // Estrategia:
    // 1. Si es hoja: insertar directamente
    // 2. Si es nodo interno:
    //    a. Encontrar el hijo correcto
    //    b. Si el hijo esta lleno, dividirlo primero
    //    c. Insertar recursivamente en el hijo apropiado
    // ===================================================================
    private void insertarEnNodoNoLleno(NodoArbolBMas nodo, int clave, String valor) {
        int posicion = nodo.getListaClaves().size() - 1;
        
        if (nodo.esHoja()) {
            // === CASO BASE: NODO HOJA ===
            // Las hojas son las unicas que almacenan datos en un arbol B+
            // Insertar la clave y valor manteniendo el orden
            nodo.insertarClave(clave, valor);
            
        } else {
            // === CASO RECURSIVO: NODO INTERNO ===
            // Los nodos internos solo tienen claves guia, no datos
            // Debemos encontrar el hijo correcto donde continuar la busqueda
            
            // Encontrar la posicion del hijo correcto
            // Empezamos desde el final y retrocedemos mientras la clave sea menor
            while (posicion >= 0 && clave < nodo.getListaClaves().get(posicion)) {
                posicion--;
            }
            posicion++;  // Ajustar para obtener el indice del hijo (posicion + 1)
            
            // Obtener el hijo donde debemos insertar
            NodoArbolBMas hijo = nodo.getListaHijos().get(posicion);
            
            // === DIVISION PREVENTIVA ===
            // Si el hijo esta lleno, dividirlo ANTES de descender
            // Esto garantiza que siempre insertamos en nodos no llenos
            if (hijo.estaLleno(orden)) {
                dividirHijo(nodo, posicion, hijo);
                
                // Despues de dividir, hay una nueva clave en el padre
                // Debemos determinar si insertamos en el hijo original o en el nuevo
                if (clave > nodo.getListaClaves().get(posicion)) {
                    posicion++;  // Insertar en el nuevo hijo (derecha)
                }
            }
            
            // Continuar la insercion recursivamente en el hijo apropiado
            insertarEnNodoNoLleno(nodo.getListaHijos().get(posicion), clave, valor);
        }
    }

    // Metodo privado para dividir un nodo hijo lleno
    // El padre debe tener espacio para recibir la clave que sube
    // Este metodo divide el nodo y actualiza el padre con la nueva estructura
    private void dividirHijo(NodoArbolBMas padre, int indice, NodoArbolBMas nodoLleno) {
        // Dividir el nodo lleno
        // El metodo dividir() retorna un objeto con el nuevo nodo y la clave que sube
        NodoArbolBMas.ResultadoDivision resultado = nodoLleno.dividir(orden);
        
        // Extraer el nuevo nodo y la clave que sube al padre
        NodoArbolBMas nuevoNodo = resultado.nuevoNodo;
        int claveSube = resultado.claveSube;
        
        // === ACTUALIZAR EL PADRE ===
        // Insertar la clave en el padre en la posicion correcta
        padre.getListaClaves().add(indice, claveSube);
        
        // Insertar el nuevo nodo como hijo a la derecha de la posicion
        // El hijo original (nodoLleno) ya esta en la posicion 'indice'
        // El nuevo nodo va en la posicion 'indice + 1'
        padre.getListaHijos().add(indice + 1, nuevoNodo);
    }

    // ===================================================================
    // METODO PUBLICO: BUSCAR
    // ===================================================================
    // Busca una clave en el arbol y retorna su valor asociado
    //
    // Como funciona:
    // 1. Navega desde la raiz hasta las hojas siguiendo las claves guia
    // 2. Solo las hojas contienen los valores reales
    // 3. Retorna el valor si lo encuentra, o null si no existe
    //
    // Complejidad: O(log n) donde n es el numero de elementos
    // ===================================================================
    public String buscar(int clave) {
        return buscarEnNodo(this.raiz, clave);
    }

    // ===================================================================
    // METODO PRIVADO: BUSCAR EN NODO
    // ===================================================================
    // Busca recursivamente una clave empezando desde un nodo dado
    // ===================================================================
    private String buscarEnNodo(NodoArbolBMas nodo, int clave) {
        int i = 0;
        
        // === PASO 1: ENCONTRAR LA POSICION ===
        // Buscar donde deberia estar la clave en este nodo
        // Avanzamos mientras la clave buscada sea mayor que las claves actuales
        while (i < nodo.getListaClaves().size() && clave > nodo.getListaClaves().get(i)) {
            i++;
        }
        
        // === PASO 2: VERIFICAR SI ENCONTRAMOS LA CLAVE ===
        if (i < nodo.getListaClaves().size() && clave == nodo.getListaClaves().get(i)) {
            if (nodo.esHoja()) {
                // === EXITO: ENCONTRAMOS EL VALOR ===
                // Solo las hojas tienen valores, retornarlo
                return nodo.getListaValores().get(i);
            }
            // Si es nodo interno, la clave es solo una guia
            // El valor real esta en una hoja, debemos continuar buscando
        }
        
        // === PASO 3: VERIFICAR SI LLEGAMOS A UNA HOJA ===
        if (nodo.esHoja()) {
            // Si es hoja y no encontramos la clave, entonces no existe
            return null;
        }
        
        // === PASO 4: CONTINUAR LA BUSQUEDA RECURSIVAMENTE ===
        // Si es nodo interno, descender al hijo correspondiente
        return buscarEnNodo(nodo.getListaHijos().get(i), clave);
    }

    // ===================================================================
    // METODO PUBLICO: ELIMINAR CON REBALANCEO COMPLETO
    // ===================================================================
    // Elimina una clave del arbol y mantiene las propiedades del Arbol B+
    //
    // Despues de eliminar, si un nodo queda con menos de la cantidad minima
    // de claves (orden/2), se intenta:
    // 1. Pedir prestado de un hermano si tiene claves de sobra
    // 2. Fusionar con un hermano si ninguno tiene claves extras
    //
    // Retorna: true si la clave fue eliminada, false si no existia
    // ===================================================================
    public boolean eliminar(int clave) {
        if (this.raiz == null) {
            return false;
        }
        
        // Intentar eliminar la clave del arbol
        boolean eliminado = eliminarConRebalanceo(this.raiz, null, -1, clave);
        
        // === AJUSTAR LA RAIZ SI ES NECESARIO ===
        // Si la raiz queda vacia y no es hoja, el unico hijo se convierte en la nueva raiz
        if (this.raiz.getListaClaves().isEmpty() && !this.raiz.esHoja()) {
            if (!this.raiz.getListaHijos().isEmpty()) {
                this.raiz = this.raiz.getListaHijos().get(0);
            }
        }
        
        return eliminado;
    }

    // ===================================================================
    // METODO PRIVADO: ELIMINAR CON REBALANCEO
    // ===================================================================
    // Elimina recursivamente y rebalancea cuando es necesario
    //
    // Parametros:
    //   - nodo: nodo actual en la recursion
    //   - padre: nodo padre (null si es raiz)
    //   - indiceEnPadre: posicion del nodo actual en la lista de hijos del padre
    //   - clave: clave a eliminar
    // ===================================================================
    private boolean eliminarConRebalanceo(NodoArbolBMas nodo, NodoArbolBMas padre, 
                                          int indiceEnPadre, int clave) {
        int i = 0;
        
        // === PASO 1: BUSCAR LA POSICION DE LA CLAVE ===
        while (i < nodo.getListaClaves().size() && clave > nodo.getListaClaves().get(i)) {
            i++;
        }
        
        if (nodo.esHoja()) {
            // === CASO BASE: NODO HOJA ===
            // Verificar si la clave existe en esta hoja
            if (i < nodo.getListaClaves().size() && clave == nodo.getListaClaves().get(i)) {
                // Eliminar la clave y su valor
                nodo.getListaClaves().remove(i);
                nodo.getListaValores().remove(i);
                
                // === VERIFICAR SI NECESITA REBALANCEO ===
                // Calcular el minimo de claves permitidas
                int minimoClaves = (nodo == raiz) ? 1 : (orden / 2);
                
                // Si queda con menos claves del minimo, rebalancear
                if (nodo.getListaClaves().size() < minimoClaves && padre != null) {
                    rebalancear(padre, indiceEnPadre);
                }
                
                return true;
            }
            // La clave no existe
            return false;
            
        } else {
            // === CASO RECURSIVO: NODO INTERNO ===
            // Obtener el hijo donde continuar la busqueda
            NodoArbolBMas hijo = nodo.getListaHijos().get(i);
            
            // Eliminar recursivamente
            boolean eliminado = eliminarConRebalanceo(hijo, nodo, i, clave);
            
            if (eliminado) {
                // === ACTUALIZAR CLAVES GUIA ===
                // Las claves guia deben reflejar la primera clave de cada subarbol
                actualizarClavesGuia(nodo);
                
                // === VERIFICAR SI EL HIJO NECESITA REBALANCEO ===
                int minimoClaves = (hijo == raiz) ? 1 : (orden / 2);
                
                if (hijo.getListaClaves().size() < minimoClaves) {
                    rebalancear(nodo, i);
                }
            }
            
            return eliminado;
        }
    }

    // ===================================================================
    // METODO PRIVADO: REBALANCEAR
    // ===================================================================
    // Rebalancea un nodo hijo que tiene menos claves del minimo
    //
    // Estrategia:
    // 1. Intentar pedir prestado del hermano izquierdo
    // 2. Si no se puede, intentar del hermano derecho
    // 3. Si ninguno puede prestar, fusionar con un hermano
    //
    // Parametros:
    //   - padre: nodo padre del hijo que necesita rebalanceo
    //   - indiceHijo: posicion del hijo en la lista de hijos del padre
    // ===================================================================
    private void rebalancear(NodoArbolBMas padre, int indiceHijo) {
        NodoArbolBMas hijo = padre.getListaHijos().get(indiceHijo);
        
        // Obtener hermanos si existen
        NodoArbolBMas hermanoIzq = (indiceHijo > 0) ? 
                                   padre.getListaHijos().get(indiceHijo - 1) : null;
        NodoArbolBMas hermanoDer = (indiceHijo < padre.getListaHijos().size() - 1) ? 
                                   padre.getListaHijos().get(indiceHijo + 1) : null;
        
        // Calcular el minimo de claves que debe tener cada nodo
        int minimoClaves = orden / 2;
        
        // === OPCION 1: PEDIR PRESTADO DEL HERMANO IZQUIERDO ===
        if (hermanoIzq != null && hermanoIzq.getListaClaves().size() > minimoClaves) {
            pedirPrestadoIzquierdo(padre, indiceHijo, hijo, hermanoIzq);
            return;
        }
        
        // === OPCION 2: PEDIR PRESTADO DEL HERMANO DERECHO ===
        if (hermanoDer != null && hermanoDer.getListaClaves().size() > minimoClaves) {
            pedirPrestadoDerecho(padre, indiceHijo, hijo, hermanoDer);
            return;
        }
        
        // === OPCION 3: FUSIONAR CON UN HERMANO ===
        // Preferir fusionar con el hermano izquierdo si existe
        if (hermanoIzq != null) {
            fusionarConHermanoIzquierdo(padre, indiceHijo, hijo, hermanoIzq);
        } else if (hermanoDer != null) {
            fusionarConHermanoDerecho(padre, indiceHijo, hijo, hermanoDer);
        }
    }

    // ===================================================================
    // METODO PRIVADO: PEDIR PRESTADO DEL HERMANO IZQUIERDO
    // ===================================================================
    // Mueve la ultima clave del hermano izquierdo al hijo actual
    //
    // Proceso:
    // - En hojas: mover directamente clave y valor
    // - En nodos internos: mover clave del padre al hijo, ultima clave
    //   del hermano al padre, y ultimo hijo del hermano al hijo actual
    // ===================================================================
    private void pedirPrestadoIzquierdo(NodoArbolBMas padre, int indiceHijo, 
                                        NodoArbolBMas hijo, NodoArbolBMas hermanoIzq) {
        if (hijo.esHoja()) {
            // === CASO HOJA ===
            // Mover la ultima clave y valor del hermano izquierdo al inicio del hijo
            int ultimaClaveHermano = hermanoIzq.getListaClaves().remove(
                                     hermanoIzq.getListaClaves().size() - 1);
            String ultimoValorHermano = hermanoIzq.getListaValores().remove(
                                        hermanoIzq.getListaValores().size() - 1);
            
            hijo.getListaClaves().add(0, ultimaClaveHermano);
            hijo.getListaValores().add(0, ultimoValorHermano);
            
            // Actualizar la clave guia en el padre
            // La clave guia debe ser la primera clave del hijo actual
            padre.getListaClaves().set(indiceHijo - 1, hijo.getListaClaves().get(0));
            
        } else {
            // === CASO NODO INTERNO ===
            // Mover la clave guia del padre al inicio del hijo
            int claveDelPadre = padre.getListaClaves().get(indiceHijo - 1);
            hijo.getListaClaves().add(0, claveDelPadre);
            
            // Mover la ultima clave del hermano al padre
            int ultimaClaveHermano = hermanoIzq.getListaClaves().remove(
                                     hermanoIzq.getListaClaves().size() - 1);
            padre.getListaClaves().set(indiceHijo - 1, ultimaClaveHermano);
            
            // Mover el ultimo hijo del hermano al inicio del hijo actual
            NodoArbolBMas ultimoHijoHermano = hermanoIzq.getListaHijos().remove(
                                              hermanoIzq.getListaHijos().size() - 1);
            hijo.getListaHijos().add(0, ultimoHijoHermano);
        }
    }

    // ===================================================================
    // METODO PRIVADO: PEDIR PRESTADO DEL HERMANO DERECHO
    // ===================================================================
    // Mueve la primera clave del hermano derecho al hijo actual
    //
    // Proceso:
    // - En hojas: mover directamente clave y valor
    // - En nodos internos: mover clave del padre al hijo, primera clave
    //   del hermano al padre, y primer hijo del hermano al hijo actual
    // ===================================================================
    private void pedirPrestadoDerecho(NodoArbolBMas padre, int indiceHijo, 
                                      NodoArbolBMas hijo, NodoArbolBMas hermanoDer) {
        if (hijo.esHoja()) {
            // === CASO HOJA ===
            // Mover la primera clave y valor del hermano derecho al final del hijo
            int primeraClaveHermano = hermanoDer.getListaClaves().remove(0);
            String primerValorHermano = hermanoDer.getListaValores().remove(0);
            
            hijo.getListaClaves().add(primeraClaveHermano);
            hijo.getListaValores().add(primerValorHermano);
            
            // Actualizar la clave guia en el padre
            // La clave guia debe ser la nueva primera clave del hermano derecho
            padre.getListaClaves().set(indiceHijo, hermanoDer.getListaClaves().get(0));
            
        } else {
            // === CASO NODO INTERNO ===
            // Mover la clave guia del padre al final del hijo
            int claveDelPadre = padre.getListaClaves().get(indiceHijo);
            hijo.getListaClaves().add(claveDelPadre);
            
            // Mover la primera clave del hermano al padre
            int primeraClaveHermano = hermanoDer.getListaClaves().remove(0);
            padre.getListaClaves().set(indiceHijo, primeraClaveHermano);
            
            // Mover el primer hijo del hermano al final del hijo actual
            NodoArbolBMas primerHijoHermano = hermanoDer.getListaHijos().remove(0);
            hijo.getListaHijos().add(primerHijoHermano);
        }
    }

    // ===================================================================
    // METODO PRIVADO: FUSIONAR CON HERMANO IZQUIERDO
    // ===================================================================
    // Fusiona el hijo actual con su hermano izquierdo
    // Todas las claves del hijo se mueven al hermano izquierdo
    //
    // Proceso:
    // - En hojas: copiar claves y valores, actualizar enlaces
    // - En nodos internos: bajar clave del padre, copiar claves e hijos
    // - Eliminar el hijo fusionado del padre
    // ===================================================================
    private void fusionarConHermanoIzquierdo(NodoArbolBMas padre, int indiceHijo, 
                                             NodoArbolBMas hijo, NodoArbolBMas hermanoIzq) {
        if (hijo.esHoja()) {
            // === CASO HOJA ===
            // Agregar todas las claves y valores del hijo al hermano izquierdo
            hermanoIzq.getListaClaves().addAll(hijo.getListaClaves());
            hermanoIzq.getListaValores().addAll(hijo.getListaValores());
            
            // Actualizar el enlace a la siguiente hoja
            hermanoIzq.setSiguienteHoja(hijo.getSiguienteHoja());
            
        } else {
            // === CASO NODO INTERNO ===
            // Bajar la clave guia del padre al hermano izquierdo
            int claveDelPadre = padre.getListaClaves().get(indiceHijo - 1);
            hermanoIzq.getListaClaves().add(claveDelPadre);
            
            // Agregar todas las claves del hijo al hermano izquierdo
            hermanoIzq.getListaClaves().addAll(hijo.getListaClaves());
            
            // Agregar todos los hijos del hijo al hermano izquierdo
            hermanoIzq.getListaHijos().addAll(hijo.getListaHijos());
        }
        
        // Eliminar la clave guia del padre
        padre.getListaClaves().remove(indiceHijo - 1);
        
        // Eliminar el hijo del padre (ya fue fusionado)
        padre.getListaHijos().remove(indiceHijo);
    }

    // ===================================================================
    // METODO PRIVADO: FUSIONAR CON HERMANO DERECHO
    // ===================================================================
    // Fusiona el hijo actual con su hermano derecho
    // Todas las claves del hermano derecho se mueven al hijo
    //
    // Proceso:
    // - En hojas: copiar claves y valores, actualizar enlaces
    // - En nodos internos: bajar clave del padre, copiar claves e hijos
    // - Eliminar el hermano derecho del padre
    // ===================================================================
    private void fusionarConHermanoDerecho(NodoArbolBMas padre, int indiceHijo, 
                                           NodoArbolBMas hijo, NodoArbolBMas hermanoDer) {
        if (hijo.esHoja()) {
            // === CASO HOJA ===
            // Agregar todas las claves y valores del hermano derecho al hijo
            hijo.getListaClaves().addAll(hermanoDer.getListaClaves());
            hijo.getListaValores().addAll(hermanoDer.getListaValores());
            
            // Actualizar el enlace a la siguiente hoja
            hijo.setSiguienteHoja(hermanoDer.getSiguienteHoja());
            
        } else {
            // === CASO NODO INTERNO ===
            // Bajar la clave guia del padre al hijo
            int claveDelPadre = padre.getListaClaves().get(indiceHijo);
            hijo.getListaClaves().add(claveDelPadre);
            
            // Agregar todas las claves del hermano derecho al hijo
            hijo.getListaClaves().addAll(hermanoDer.getListaClaves());
            
            // Agregar todos los hijos del hermano derecho al hijo
            hijo.getListaHijos().addAll(hermanoDer.getListaHijos());
        }
        
        // Eliminar la clave guia del padre
        padre.getListaClaves().remove(indiceHijo);
        
        // Eliminar el hermano derecho del padre (ya fue fusionado)
        padre.getListaHijos().remove(indiceHijo + 1);
    }
    
    // ===================================================================
    // METODO PRIVADO: ACTUALIZAR CLAVES GUIA
    // ===================================================================
    // Actualiza las claves guia de un nodo interno para que reflejen
    // correctamente la primera clave de cada subarbol
    //
    // Importante: Las claves guia son fundamentales en el Arbol B+ porque
    // permiten navegar correctamente hacia las hojas donde estan los datos
    // ===================================================================
    private void actualizarClavesGuia(NodoArbolBMas nodo) {
        if (nodo.esHoja()) {
            return;  // Las hojas no tienen claves guia
        }
        
        // Para cada clave guia, actualizarla con la primera clave del subarbol correspondiente
        for (int i = 0; i < nodo.getListaClaves().size(); i++) {
            NodoArbolBMas hijo = nodo.getListaHijos().get(i + 1);
            int primeraClaveHijo = obtenerPrimeraClaveSubarbol(hijo);
            nodo.getListaClaves().set(i, primeraClaveHijo);
        }
    }
    
    // ===================================================================
    // METODO PRIVADO: OBTENER PRIMERA CLAVE DE SUBARBOL
    // ===================================================================
    // Encuentra la primera clave (mas pequena) de un subarbol
    // Desciende siempre por el hijo mas a la izquierda hasta llegar a una hoja
    // ===================================================================
    private int obtenerPrimeraClaveSubarbol(NodoArbolBMas nodo) {
        // Descender hasta encontrar una hoja
        while (!nodo.esHoja()) {
            nodo = nodo.getListaHijos().get(0);
        }
        
        // Retornar la primera clave de la hoja
        return nodo.getListaClaves().get(0);
    }

    // ===================================================================
    // METODO PUBLICO: RECORRER
    // ===================================================================
    // Recorre e imprime n elementos consecutivos a partir de una clave
    //
    // Esta operacion es muy eficiente en arboles B+ porque:
    // 1. Las hojas estan enlazadas entre si (lista enlazada)
    // 2. No necesitamos subir y bajar por el arbol para cada elemento
    // 3. Una vez que encontramos la hoja inicial, solo seguimos los enlaces
    //
    // Parametros:
    //   - claveInicio: la clave desde donde empezar el recorrido
    //   - n: cantidad de elementos a mostrar
    // ===================================================================
    public void recorrer(int claveInicio, int n) {
        // Validar que n sea positivo
        if (n <= 0) {
            System.out.println("El numero de elementos debe ser mayor a 0");
            return;
        }
        
        // === PASO 1: ENCONTRAR LA HOJA INICIAL ===
        // Buscar la hoja que contiene o deberia contener la clave de inicio
        NodoArbolBMas hojaInicio = encontrarHoja(this.raiz, claveInicio);
        
        if (hojaInicio == null) {
            System.out.println("No se encontraron elementos");
            return;
        }
        
        // === PASO 2: ENCONTRAR LA POSICION DE INICIO ===
        // Buscar la primera clave >= claveInicio en la hoja
        int posicion = 0;
        while (posicion < hojaInicio.getListaClaves().size() && 
               claveInicio > hojaInicio.getListaClaves().get(posicion)) {
            posicion++;
        }
        
        // === PASO 3: RECORRER E IMPRIMIR ===
        // Usar los enlaces entre hojas para recorrer eficientemente
        int contador = 0;
        NodoArbolBMas hojaActual = hojaInicio;
        
        System.out.println("\n--- Recorrido de " + n + " elementos desde la clave " + claveInicio + " ---");
        
        while (contador < n && hojaActual != null) {
            // Recorrer los elementos de la hoja actual
            while (posicion < hojaActual.getListaClaves().size() && contador < n) {
                int clave = hojaActual.getListaClaves().get(posicion);
                String valor = hojaActual.getListaValores().get(posicion);
                System.out.println("Clave: " + clave + " -> Valor: " + valor);
                posicion++;
                contador++;
            }
            
            // === PASO 4: AVANZAR A LA SIGUIENTE HOJA ===
            // Esta es la ventaja del arbol B+: las hojas estan enlazadas
            if (contador < n) {
                hojaActual = hojaActual.getSiguienteHoja();
                posicion = 0;  // Reiniciar posicion para la nueva hoja
            }
        }
        
        // Informar si no habia suficientes elementos
        if (contador < n) {
            System.out.println("(Se mostraron solo " + contador + " elementos, no hay mas en el arbol)");
        }
        System.out.println("--- Fin del recorrido ---\n");
    }

    // ===================================================================
    // METODO PRIVADO: ENCONTRAR HOJA
    // ===================================================================
    // Encuentra la hoja que contiene o deberia contener una clave dada
    // Este metodo desciende por el arbol siguiendo las claves guia
    // hasta llegar a una hoja
    // ===================================================================
    private NodoArbolBMas encontrarHoja(NodoArbolBMas nodo, int clave) {
        // Caso base: arbol vacio
        if (nodo == null) {
            return null;
        }
        
        // Caso base: llegamos a una hoja
        if (nodo.esHoja()) {
            return nodo;
        }
        
        // Caso recursivo: encontrar el hijo correcto y descender
        int i = 0;
        while (i < nodo.getListaClaves().size() && clave >= nodo.getListaClaves().get(i)) {
            i++;
        }
        
        // Descender recursivamente al hijo apropiado
        return encontrarHoja(nodo.getListaHijos().get(i), clave);
    }

    // Metodo publico para imprimir el arbol de forma visual
    public void imprimirArbol() {
        System.out.println("\n========== ESTRUCTURA DEL ARBOL B+ ==========");
        if (raiz == null) {
            System.out.println("El arbol esta vacio");
        } else {
            imprimirNodo(raiz, "", true);
        }
        System.out.println("=============================================\n");
    }

    // Metodo privado recursivo para imprimir un nodo con formato
    private void imprimirNodo(NodoArbolBMas nodo, String prefijo, boolean esUltimo) {
        System.out.print(prefijo);
        System.out.print(esUltimo ? "└── " : "├── ");
        
        // Mostrar tipo de nodo y sus claves
        String tipoNodo = nodo.esHoja() ? "HOJA" : "INTERNO";
        System.out.print("[" + tipoNodo + "] Claves: " + nodo.getListaClaves());
        
        // Si es hoja, mostrar tambien los valores
        if (nodo.esHoja()) {
            System.out.print(" | Valores: " + nodo.getListaValores());
        }
        System.out.println();
        
        // Imprimir recursivamente los hijos si es nodo interno
        if (!nodo.esHoja()) {
            String nuevoPrefijo = prefijo + (esUltimo ? "    " : "│   ");
            List<NodoArbolBMas> hijos = nodo.getListaHijos();
            for (int i = 0; i < hijos.size(); i++) {
                boolean esUltimoHijo = (i == hijos.size() - 1);
                imprimirNodo(hijos.get(i), nuevoPrefijo, esUltimoHijo);
            }
        }
    }

    // Metodo publico para imprimir todas las hojas en orden
    public void imprimirHojas() {
        System.out.println("\n========== RECORRIDO DE HOJAS ==========");
        NodoArbolBMas primeraHoja = encontrarPrimeraHoja(this.raiz);
        
        if (primeraHoja == null) {
            System.out.println("El arbol esta vacio");
            return;
        }
        
        NodoArbolBMas hojaActual = primeraHoja;
        int numeroHoja = 1;
        
        while (hojaActual != null) {
            System.out.println("Hoja " + numeroHoja + ":");
            for (int i = 0; i < hojaActual.getListaClaves().size(); i++) {
                System.out.println("  Clave: " + hojaActual.getListaClaves().get(i) + 
                                 " -> Valor: " + hojaActual.getListaValores().get(i));
            }
            hojaActual = hojaActual.getSiguienteHoja();
            numeroHoja++;
        }
        System.out.println("========================================\n");
    }

    // Metodo privado para encontrar la primera hoja del arbol (mas a la izquierda)
    private NodoArbolBMas encontrarPrimeraHoja(NodoArbolBMas nodo) {
        if (nodo == null) {
            return null;
        }
        
        while (!nodo.esHoja()) {
            nodo = nodo.getListaHijos().get(0);
        }
        
        return nodo;
    }

    // Getter para el orden del arbol
    public int getOrden() {
        return orden;
    }
}
