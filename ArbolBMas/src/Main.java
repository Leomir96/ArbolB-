import java.util.Scanner;

public class Main {

    // Colores ANSI para mejorar la interfaz (funciona en la mayoria de terminales)
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String RED = "\u001B[31m";
    private static final String BLUE = "\u001B[34m";
    private static final String MAGENTA = "\u001B[35m";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArbolBMas arbol = null;
        
        mostrarBienvenida();
        
        // Solicitar el orden del arbol al inicio
        arbol = crearArbol(scanner);
        
        // Menu principal
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            
            try {
                String entrada = scanner.nextLine().trim();
                
                if (entrada.isEmpty()) {
                    continue;
                }
                
                int opcion = Integer.parseInt(entrada);
                
                switch (opcion) {
                    case 1:
                        insertarElemento(scanner, arbol);
                        break;
                    case 2:
                        buscarElemento(scanner, arbol);
                        break;
                    case 3:
                        eliminarElemento(scanner, arbol);
                        break;
                    case 4:
                        recorrerArbol(scanner, arbol);
                        break;
                    case 5:
                        visualizarEstructura(scanner, arbol);
                        break;
                    case 6:
                        insertarMultiples(scanner, arbol);
                        break;
                    case 7:
                        cargarDatosEjemplo(scanner, arbol);
                        break;
                    case 8:
                        reiniciarArbol(scanner);
                        arbol = crearArbol(scanner);
                        break;
                    case 9:
                        mostrarAyuda();
                        break;
                    case 0:
                        mostrarDespedida();
                        continuar = false;
                        break;
                    default:
                        System.out.println(RED + "\n✗ Opcion invalida. Por favor seleccione una opcion del menu." + RESET);
                        pausar(scanner);
                }
            } catch (NumberFormatException e) {
                System.out.println(RED + "\n✗ Error: Por favor ingrese un numero valido." + RESET);
                pausar(scanner);
            } catch (Exception e) {
                System.out.println(RED + "\n✗ Error inesperado: " + e.getMessage() + RESET);
                pausar(scanner);
            }
        }
        
        scanner.close();
    }
    
    // ===================================================================
    // PANTALLA DE BIENVENIDA
    // ===================================================================
    private static void mostrarBienvenida() {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                               ║");
        System.out.println("║          " + YELLOW + "SISTEMA DE GESTION DE ARBOL B+" + CYAN + "                       ║");
        System.out.println("║                                                               ║");
        System.out.println("║     Simulador de estructura de datos para bases de datos     ║");
        System.out.println("║              y sistemas de archivos                           ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }
    
    // ===================================================================
    // CREAR ARBOL
    // ===================================================================
    private static ArbolBMas crearArbol(Scanner scanner) {
        ArbolBMas arbol = null;
        
        while (arbol == null) {
            try {
                System.out.println(BLUE + "\n┌───────────────────────────────────────────────────────────┐");
                System.out.println("│              CONFIGURACION DEL ARBOL B+                   │");
                System.out.println("└───────────────────────────────────────────────────────────┘" + RESET);
                System.out.println("\n" + YELLOW + "El orden determina el numero de claves por nodo:" + RESET);
                System.out.println("  • Orden 3: Cada nodo tiene entre 2-2 claves (minimo para B+)");
                System.out.println("  • Orden 4: Cada nodo tiene entre 2-3 claves (recomendado)");
                System.out.println("  • Orden 5: Cada nodo tiene entre 3-4 claves");
                System.out.println("  • Mayor orden: Mas claves por nodo, arbol mas ancho");
                
                System.out.print("\n" + GREEN + "Ingrese el orden del arbol (minimo 3, recomendado 4): " + RESET);
                String entrada = scanner.nextLine().trim();
                int orden = Integer.parseInt(entrada);
                
                if (orden < 3) {
                    System.out.println(RED + "\n✗ Error: El orden debe ser al menos 3" + RESET);
                    System.out.println("  Presione Enter para intentar nuevamente...");
                    scanner.nextLine();
                } else {
                    arbol = new ArbolBMas(orden);
                    System.out.println(GREEN + "\n✓ ¡Arbol B+ creado exitosamente!" + RESET);
                    System.out.println("  Orden: " + orden);
                    System.out.println("  Claves por nodo: " + (orden/2) + " a " + (orden-1));
                    System.out.println("\n  Presione Enter para continuar...");
                    scanner.nextLine();
                }
            } catch (NumberFormatException e) {
                System.out.println(RED + "\n✗ Error: Ingrese un numero valido" + RESET);
                System.out.println("  Presione Enter para intentar nuevamente...");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println(RED + "\n✗ Error: " + e.getMessage() + RESET);
                System.out.println("  Presione Enter para intentar nuevamente...");
                scanner.nextLine();
            }
        }
        
        return arbol;
    }
    
    // ===================================================================
    // MOSTRAR MENU PRINCIPAL
    // ===================================================================
    private static void mostrarMenu() {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                      MENU PRINCIPAL                           ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
        System.out.println(YELLOW + "  OPERACIONES BASICAS:" + RESET);
        System.out.println("    1. Insertar un elemento");
        System.out.println("    2. Buscar un elemento");
        System.out.println("    3. Eliminar un elemento");
        System.out.println();
        System.out.println(YELLOW + "  OPERACIONES DE VISUALIZACION:" + RESET);
        System.out.println("    4. Recorrer desde una clave");
        System.out.println("    5. Visualizar estructura del arbol");
        System.out.println();
        System.out.println(YELLOW + "  UTILIDADES:" + RESET);
        System.out.println("    6. Insertar multiples elementos");
        System.out.println("    7. Cargar datos de ejemplo");
        System.out.println("    8. Reiniciar arbol");
        System.out.println();
        System.out.println(YELLOW + "  AYUDA Y SALIDA:" + RESET);
        System.out.println("    9. Ver ayuda sobre Arboles B+");
        System.out.println("    0. Salir del programa");
        System.out.println();
        System.out.println(CYAN + "───────────────────────────────────────────────────────────────" + RESET);
        System.out.print(GREEN + "Seleccione una opcion: " + RESET);
    }
    
    // ===================================================================
    // INSERTAR UN ELEMENTO
    // ===================================================================
    private static void insertarElemento(Scanner scanner, ArbolBMas arbol) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                   INSERTAR ELEMENTO                           ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        try {
            System.out.print("\n" + YELLOW + "Ingrese la clave (numero entero): " + RESET);
            String entradaClave = scanner.nextLine().trim();
            int clave = Integer.parseInt(entradaClave);
            
            // Verificar si la clave ya existe
            String valorExistente = arbol.buscar(clave);
            if (valorExistente != null) {
                System.out.println(YELLOW + "\n⚠ Advertencia: La clave " + clave + " ya existe con valor: " + valorExistente + RESET);
                System.out.print("¿Desea reemplazarla? (s/n): ");
                String respuesta = scanner.nextLine().trim().toLowerCase();
                if (!respuesta.equals("s") && !respuesta.equals("si")) {
                    System.out.println(BLUE + "\nOperacion cancelada." + RESET);
                    pausar(scanner);
                    return;
                }
                // Si el usuario quiere reemplazar, primero eliminamos la vieja
                arbol.eliminar(clave);
            }
            
            System.out.print(YELLOW + "Ingrese el valor (texto): " + RESET);
            String valor = scanner.nextLine().trim();
            
            if (valor.isEmpty()) {
                System.out.println(RED + "\n✗ Error: El valor no puede estar vacio" + RESET);
                pausar(scanner);
                return;
            }
            
            arbol.insertar(clave, valor);
            System.out.println(GREEN + "\n✓ ¡Elemento insertado exitosamente!" + RESET);
            System.out.println("  Clave: " + clave);
            System.out.println("  Valor: " + valor);
            
            System.out.print("\n¿Desea ver la estructura actualizada del arbol? (s/n): ");
            String respuesta = scanner.nextLine().trim().toLowerCase();
            if (respuesta.equals("s") || respuesta.equals("si")) {
                arbol.imprimirArbol();
            }
            
        } catch (NumberFormatException e) {
            System.out.println(RED + "\n✗ Error: La clave debe ser un numero entero valido" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n✗ Error al insertar: " + e.getMessage() + RESET);
        }
        
        pausar(scanner);
    }
    
    // ===================================================================
    // BUSCAR UN ELEMENTO
    // ===================================================================
    private static void buscarElemento(Scanner scanner, ArbolBMas arbol) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    BUSCAR ELEMENTO                            ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        try {
            System.out.print("\n" + YELLOW + "Ingrese la clave a buscar: " + RESET);
            String entrada = scanner.nextLine().trim();
            int clave = Integer.parseInt(entrada);
            
            System.out.println(BLUE + "\nBuscando clave " + clave + "..." + RESET);
            
            String valor = arbol.buscar(clave);
            
            if (valor != null) {
                System.out.println(GREEN + "\n✓ ¡Elemento encontrado!" + RESET);
                System.out.println("┌─────────────────────────────────────┐");
                System.out.println("│  Clave: " + String.format("%-26d", clave) + "│");
                System.out.println("│  Valor: " + String.format("%-26s", valor) + "│");
                System.out.println("└─────────────────────────────────────┘");
            } else {
                System.out.println(RED + "\n✗ Elemento no encontrado" + RESET);
                System.out.println("  La clave " + clave + " no existe en el arbol");
                
                System.out.print("\n¿Desea insertarla ahora? (s/n): ");
                String respuesta = scanner.nextLine().trim().toLowerCase();
                if (respuesta.equals("s") || respuesta.equals("si")) {
                    System.out.print("Ingrese el valor: ");
                    String nuevoValor = scanner.nextLine().trim();
                    if (!nuevoValor.isEmpty()) {
                        arbol.insertar(clave, nuevoValor);
                        System.out.println(GREEN + "✓ Elemento insertado exitosamente!" + RESET);
                    }
                }
            }
            
        } catch (NumberFormatException e) {
            System.out.println(RED + "\n✗ Error: Ingrese un numero entero valido" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n✗ Error al buscar: " + e.getMessage() + RESET);
        }
        
        pausar(scanner);
    }
    
    // ===================================================================
    // ELIMINAR UN ELEMENTO
    // ===================================================================
    private static void eliminarElemento(Scanner scanner, ArbolBMas arbol) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                   ELIMINAR ELEMENTO                           ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        try {
            System.out.print("\n" + YELLOW + "Ingrese la clave a eliminar: " + RESET);
            String entrada = scanner.nextLine().trim();
            int clave = Integer.parseInt(entrada);
            
            // Primero buscar para mostrar que se va a eliminar
            String valor = arbol.buscar(clave);
            
            if (valor != null) {
                System.out.println("\nElemento encontrado:");
                System.out.println("  Clave: " + clave);
                System.out.println("  Valor: " + valor);
                
                System.out.print(RED + "\n¿Esta seguro que desea eliminar este elemento? (s/n): " + RESET);
                String confirmacion = scanner.nextLine().trim().toLowerCase();
                
                if (confirmacion.equals("s") || confirmacion.equals("si")) {
                    boolean eliminado = arbol.eliminar(clave);
                    
                    if (eliminado) {
                        System.out.println(GREEN + "\n✓ ¡Elemento eliminado exitosamente!" + RESET);
                        System.out.println("  La clave " + clave + " ha sido removida del arbol");
                        
                        System.out.print("\n¿Desea ver la estructura actualizada? (s/n): ");
                        String respuesta = scanner.nextLine().trim().toLowerCase();
                        if (respuesta.equals("s") || respuesta.equals("si")) {
                            arbol.imprimirArbol();
                        }
                    } else {
                        System.out.println(RED + "\n✗ Error al eliminar el elemento" + RESET);
                    }
                } else {
                    System.out.println(BLUE + "\nOperacion cancelada" + RESET);
                }
            } else {
                System.out.println(RED + "\n✗ Elemento no encontrado" + RESET);
                System.out.println("  La clave " + clave + " no existe en el arbol");
            }
            
        } catch (NumberFormatException e) {
            System.out.println(RED + "\n✗ Error: Ingrese un numero entero valido" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n✗ Error al eliminar: " + e.getMessage() + RESET);
        }
        
        pausar(scanner);
    }
    
    // ===================================================================
    // RECORRER ARBOL
    // ===================================================================
    private static void recorrerArbol(Scanner scanner, ArbolBMas arbol) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    RECORRER ARBOL                             ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println("\n" + YELLOW + "Esta operacion muestra N elementos consecutivos a partir de una clave." + RESET);
        System.out.println("Aprovecha que las hojas del Arbol B+ estan enlazadas entre si.\n");
        
        try {
            System.out.print(YELLOW + "Ingrese la clave de inicio: " + RESET);
            String entradaClave = scanner.nextLine().trim();
            int claveInicio = Integer.parseInt(entradaClave);
            
            System.out.print(YELLOW + "Ingrese la cantidad de elementos a mostrar: " + RESET);
            String entradaCantidad = scanner.nextLine().trim();
            int cantidad = Integer.parseInt(entradaCantidad);
            
            if (cantidad <= 0) {
                System.out.println(RED + "\n✗ Error: La cantidad debe ser mayor a 0" + RESET);
            } else {
                arbol.recorrer(claveInicio, cantidad);
            }
            
        } catch (NumberFormatException e) {
            System.out.println(RED + "\n✗ Error: Ingrese numeros validos" + RESET);
        } catch (Exception e) {
            System.out.println(RED + "\n✗ Error: " + e.getMessage() + RESET);
        }
        
        pausar(scanner);
    }
    
    // ===================================================================
    // VISUALIZAR ESTRUCTURA
    // ===================================================================
    private static void visualizarEstructura(Scanner scanner, ArbolBMas arbol) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                VISUALIZAR ESTRUCTURA                          ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println("\n" + YELLOW + "Seleccione el tipo de visualizacion:" + RESET);
        System.out.println("  1. Estructura completa del arbol (jerarquia)");
        System.out.println("  2. Solo las hojas (datos)");
        System.out.println("  3. Ambas vistas");
        
        System.out.print("\n" + GREEN + "Opcion: " + RESET);
        String opcion = scanner.nextLine().trim();
        
        switch (opcion) {
            case "1":
                arbol.imprimirArbol();
                break;
            case "2":
                arbol.imprimirHojas();
                break;
            case "3":
                arbol.imprimirArbol();
                arbol.imprimirHojas();
                break;
            default:
                System.out.println(RED + "\n✗ Opcion invalida" + RESET);
        }
        
        pausar(scanner);
    }
    
    // ===================================================================
    // INSERTAR MULTIPLES ELEMENTOS
    // ===================================================================
    private static void insertarMultiples(Scanner scanner, ArbolBMas arbol) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║              INSERTAR MULTIPLES ELEMENTOS                     ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println("\n" + YELLOW + "Ingrese pares clave-valor separados por coma." + RESET);
        System.out.println("Ejemplo: 10,Diez,20,Veinte,30,Treinta\n");
        
        System.out.print(GREEN + "Ingrese los datos: " + RESET);
        String entrada = scanner.nextLine().trim();
        
        if (entrada.isEmpty()) {
            System.out.println(RED + "\n✗ No se ingresaron datos" + RESET);
            pausar(scanner);
            return;
        }
        
        String[] datos = entrada.split(",");
        
        if (datos.length % 2 != 0) {
            System.out.println(RED + "\n✗ Error: Debe ingresar pares clave-valor completos" + RESET);
            pausar(scanner);
            return;
        }
        
        int insertados = 0;
        int errores = 0;
        
        System.out.println("\n" + BLUE + "Insertando elementos..." + RESET);
        
        for (int i = 0; i < datos.length; i += 2) {
            try {
                int clave = Integer.parseInt(datos[i].trim());
                String valor = datos[i + 1].trim();
                
                arbol.insertar(clave, valor);
                System.out.println(GREEN + "  ✓ " + RESET + "Insertado: " + clave + " -> " + valor);
                insertados++;
                
            } catch (NumberFormatException e) {
                System.out.println(RED + "  ✗ " + RESET + "Error: Clave invalida '" + datos[i] + "'");
                errores++;
            } catch (Exception e) {
                System.out.println(RED + "  ✗ " + RESET + "Error al insertar: " + e.getMessage());
                errores++;
            }
        }
        
        System.out.println("\n" + CYAN + "Resumen:" + RESET);
        System.out.println("  Elementos insertados: " + insertados);
        System.out.println("  Errores: " + errores);
        
        if (insertados > 0) {
            System.out.print("\n¿Desea ver la estructura del arbol? (s/n): ");
            String respuesta = scanner.nextLine().trim().toLowerCase();
            if (respuesta.equals("s") || respuesta.equals("si")) {
                arbol.imprimirArbol();
            }
        }
        
        pausar(scanner);
    }
    
    // ===================================================================
    // CARGAR DATOS DE EJEMPLO
    // ===================================================================
    private static void cargarDatosEjemplo(Scanner scanner, ArbolBMas arbol) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                 CARGAR DATOS DE EJEMPLO                       ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println("\n" + YELLOW + "Seleccione el conjunto de datos:" + RESET);
        System.out.println("  1. Conjunto pequeno (10 elementos)");
        System.out.println("  2. Conjunto mediano (20 elementos)");
        System.out.println("  3. Conjunto grande (50 elementos)");
        System.out.println("  4. Numeros consecutivos personalizados");
        
        System.out.print("\n" + GREEN + "Opcion: " + RESET);
        String opcion = scanner.nextLine().trim();
        
        int cantidad = 0;
        int inicio = 0;
        int incremento = 10;
        
        switch (opcion) {
            case "1":
                cantidad = 10;
                inicio = 10;
                break;
            case "2":
                cantidad = 20;
                inicio = 10;
                incremento = 5;
                break;
            case "3":
                cantidad = 50;
                inicio = 10;
                incremento = 2;
                break;
            case "4":
                try {
                    System.out.print("Numero inicial: ");
                    inicio = Integer.parseInt(scanner.nextLine().trim());
                    System.out.print("Cantidad de elementos: ");
                    cantidad = Integer.parseInt(scanner.nextLine().trim());
                    System.out.print("Incremento entre numeros: ");
                    incremento = Integer.parseInt(scanner.nextLine().trim());
                } catch (Exception e) {
                    System.out.println(RED + "\n✗ Datos invalidos" + RESET);
                    pausar(scanner);
                    return;
                }
                break;
            default:
                System.out.println(RED + "\n✗ Opcion invalida" + RESET);
                pausar(scanner);
                return;
        }
        
        System.out.println("\n" + BLUE + "Cargando " + cantidad + " elementos..." + RESET);
        
        int clave = inicio;
        for (int i = 0; i < cantidad; i++) {
            String valor = "Elemento_" + clave;
            arbol.insertar(clave, valor);
            if (i % 10 == 0 || i == cantidad - 1) {
                System.out.print(".");
            }
            clave += incremento;
        }
        
        System.out.println(GREEN + "\n\n✓ ¡" + cantidad + " elementos cargados exitosamente!" + RESET);
        
        System.out.print("\n¿Desea ver la estructura del arbol? (s/n): ");
        String respuesta = scanner.nextLine().trim().toLowerCase();
        if (respuesta.equals("s") || respuesta.equals("si")) {
            arbol.imprimirArbol();
        }
        
        pausar(scanner);
    }
    
    // ===================================================================
    // REINICIAR ARBOL
    // ===================================================================
    private static void reiniciarArbol(Scanner scanner) {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    REINICIAR ARBOL                            ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println(RED + "\n⚠ ADVERTENCIA: Esta accion eliminara todos los datos del arbol." + RESET);
        System.out.print("\n¿Esta seguro que desea continuar? (s/n): ");
        String confirmacion = scanner.nextLine().trim().toLowerCase();
        
        if (confirmacion.equals("s") || confirmacion.equals("si")) {
            System.out.println(GREEN + "\nReiniciando arbol..." + RESET);
        } else {
            System.out.println(BLUE + "\nOperacion cancelada" + RESET);
            pausar(scanner);
        }
    }
    
    // ===================================================================
    // MOSTRAR AYUDA
    // ===================================================================
    private static void mostrarAyuda() {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                   AYUDA - ARBOL B+                            ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println("\n" + YELLOW + "¿Que es un Arbol B+?" + RESET);
        System.out.println("  Es una estructura de datos balanceada usada en bases de datos");
        System.out.println("  y sistemas de archivos para almacenar y recuperar datos");
        System.out.println("  eficientemente.");
        
        System.out.println("\n" + YELLOW + "Caracteristicas principales:" + RESET);
        System.out.println("  • Todos los datos se almacenan en las hojas");
        System.out.println("  • Los nodos internos solo contienen claves guia");
        System.out.println("  • Las hojas estan enlazadas entre si");
        System.out.println("  • Siempre se mantiene balanceado automaticamente");
        System.out.println("  • Cada nodo tiene entre orden/2 y orden-1 claves");
        
        System.out.println("\n" + YELLOW + "Operaciones disponibles:" + RESET);
        System.out.println("  • INSERTAR: Agrega un par clave-valor al arbol");
        System.out.println("  • BUSCAR: Encuentra un valor dada su clave");
        System.out.println("  • ELIMINAR: Remueve un elemento del arbol");
        System.out.println("  • RECORRER: Muestra N elementos consecutivos");
        
        System.out.println("\n" + YELLOW + "Ventajas del Arbol B+:" + RESET);
        System.out.println("  • Busquedas muy rapidas: O(log n)");
        System.out.println("  • Inserciones eficientes con rebalanceo automatico");
        System.out.println("  • Recorridos secuenciales muy eficientes");
        System.out.println("  • Optimo para grandes volumenes de datos");
        
        System.out.println("\n" + YELLOW + "Aplicaciones reales:" + RESET);
        System.out.println("  • Indices de bases de datos (MySQL, PostgreSQL)");
        System.out.println("  • Sistemas de archivos (NTFS, ext4, HFS+)");
        System.out.println("  • Almacenamiento de grandes conjuntos de datos");
        
        Scanner scanner = new Scanner(System.in);
        pausar(scanner);
    }
    
    // ===================================================================
    // DESPEDIDA
    // ===================================================================
    private static void mostrarDespedida() {
        limpiarPantalla();
        System.out.println(CYAN + "╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                               ║");
        System.out.println("║          " + GREEN + "¡Gracias por usar el Sistema!" + CYAN + "                       ║");
        System.out.println("║                                                               ║");
        System.out.println("║     Sistema de Gestion de Arbol B+ - Version 1.0             ║");
        System.out.println("║                                                               ║");
        System.out.println("╚═══════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }
    
    // ===================================================================
    // UTILIDADES
    // ===================================================================
    
    private static void limpiarPantalla() {
        try {
            // Para sistemas Unix/Linux/Mac
            System.out.print("\033[H\033[2J");
            System.out.flush();
        } catch (Exception e) {
            // Si falla, simplemente imprimir lineas vacias
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    private static void pausar(Scanner scanner) {
        System.out.print("\n" + BLUE + "Presione Enter para continuar..." + RESET);
        scanner.nextLine();
    }
}
