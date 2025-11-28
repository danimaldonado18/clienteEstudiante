package com.mathewDaniela.clienteEstudiante;

// Importamos las clases generadas automáticamente por Maven wsimport
// que sirven de puente para conectar con el servidor.
import com.mathew.gestionestudiante.services.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.List;

/*
 * Autor: Daniela Maldonado
 * Fecha: 27/11/2025 Version 1.0
 * Descripcion: La clase principal del cliente.
 * Esta clase se encarga de consumir el Servicio Web SOAP.
 * Provee una interfaz de consola para que el usuario interactue con el sistema,
 * enviando y recibiendo datos del servidor (WildFly) a traves de la red.
 */
public class Main {
    public static void main(String[] args) throws IOException {

        // Configuramos el buffer para leer lo que el usuario escribe en consola
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        /*
         * Conexion con el servidor web:
         * Aqui instanciamos el cliente del servicio (Service Proxy).
         * 'EstudianteServiceImplementService' es la clase fabrica generada por el WSDL.
         * 'getEstudianteServiceImplementPort()' nos da el objeto 'service' que tiene
         * los metodos remotos crear, listar, calcular listos para usar.
         */
        EstudianteService service = new EstudianteServiceImplementService().getEstudianteServiceImplementPort();

        // Variables locales para manejar la entrada de datos temporalmente
        String nombre, apellido, correo, direccion, telefono;
        Long id, idBuscar;
        int opcion = 0;
        double n1, n2, n3, examen;

        // Bucle principal del menu se repite hasta que el usuario elija Salir
        do {
            System.out.println("\n--- Sistema de Gestión de Estudiante ---");
            System.out.println("1. Crear Estudiante");
            System.out.println("2. Ingresa Notas");
            System.out.println("3. Listar estudiantes");
            System.out.println("4. Buscar por Id");
            System.out.println("5. Salir");
            System.out.println("Seleccione una opción:");

            // Validacion basica
            // Evita que el programa se rompa si el usuario da Enter vacío o letras
            try {
                String input = br.readLine();
                if (input == null || input.isEmpty()) continue;
                opcion = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                opcion = 0; // Si falla, lo marcamos como opción inválida
            }

            switch (opcion) {
                case 1:
                    // Crear
                    // Pedimos los datos al usuario por consola
                    System.out.println("Ingrese el nombre:");
                    nombre = br.readLine();
                    System.out.println("Ingrese el apellido:");
                    apellido = br.readLine();
                    System.out.println("Ingrese el correo:");
                    correo = br.readLine();
                    System.out.println("Ingrese la direccion:");
                    direccion = br.readLine();
                    System.out.println("Ingrese el telefono:");
                    telefono = br.readLine();

                    // Empaquetamos los datos en un objeto Estudiantes (local)
                    Estudiantes estudiante = new Estudiantes();
                    estudiante.setNombre(nombre);
                    estudiante.setApellido(apellido);
                    estudiante.setCorreo(correo);
                    estudiante.setDireccion(direccion);
                    estudiante.setTelefono(telefono);

                    // Enviamos el objeto al servidor y recibimos la confirmación con el ID generado
                    Estudiantes registrado = service.estudiante(estudiante);
                    System.out.println(">> Estudiante Registrado con ID: " + registrado.getIdEstudiante());
                    break;

                case 2:
                    // Calcular notas
                    // Pedimos el ID y las notas parciales
                    System.out.println("Ingrese el ID del estudiante:");
                    id = Long.parseLong(br.readLine());
                    System.out.println("Nota 1:");
                    n1 = Double.parseDouble(br.readLine());
                    System.out.println("Nota 2:");
                    n2 = Double.parseDouble(br.readLine());
                    System.out.println("Nota 3:");
                    n3 = Double.parseDouble(br.readLine());
                    System.out.println("Examen:");
                    examen = Double.parseDouble(br.readLine());

                    // Llamada al metodo remoto: El servidor hace la matemática y nos devuelve el objeto Notas
                    Notas promedio = service.calcularNotas(id, n1, n2, n3, examen);

                    // Verificamos si el servidor encontró al estudiante
                    if (promedio != null) {
                        System.out.printf(">> Promedio: %.2f\n", promedio.getPromedio());
                        System.out.println(">> Estado: " + promedio.getEstado());
                    } else {
                        System.out.println("Error: Estudiante no encontrado.");
                    }
                    break;

                case 3:
                    // Listar
                    // Solicitamos la lista completa al servidor
                    List<Estudiantes> lista = service.listar();
                    System.out.println("\n--- Lista de Estudiantes ---");

                    // Iteramos sobre la lista recibida para imprimir cada registro
                    for (Estudiantes e : lista) {
                        System.out.println("ID: " + e.getIdEstudiante() + " | " + e.getNombre() + " " + e.getApellido());
                    }
                    break;

                case 4:
                    // Buscar
                    System.out.println("Ingrese el ID a buscar:");
                    idBuscar = Long.parseLong(br.readLine());

                    // Buscamos si el estudiante existe
                    Estudiantes encontrado = service.buscarPorId(idBuscar);

                    if (encontrado != null) {
                        System.out.println(">> Encontrado: " + encontrado.getNombre() + " " + encontrado.getApellido());

                        // Si existe, hacemos una segunda llamada para traer sus notas
                        Notas notas = service.obtenerNotas(idBuscar);
                        if (notas != null) {
                            System.out.println("   Promedio: " + notas.getPromedio() + " (" + notas.getEstado() + ")");
                        } else {
                            System.out.println("   (Sin notas registradas)");
                        }
                    } else {
                        System.out.println("Estudiante no encontrado.");
                    }
                    break;

                case 5:
                    System.out.println("Saliendo...");
                    break;

                default:
                    System.out.println("Opción no válida.");
            }
        } while (opcion != 5);
    }
}