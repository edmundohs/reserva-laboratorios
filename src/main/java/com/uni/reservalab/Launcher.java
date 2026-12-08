package com.uni.reservalab;

/**
 * Punto de entrada del .jar ejecutable.
 *
 * Cuando una clase que extiende javafx.application.Application es la clase principal de un .jar
 * que corre en el classpath, la JVM responde "Error: JavaFX runtime components are missing". Esta clase
 * no extiende Application: solo delega en {@link App#main(String[])}, y con eso el .jar
 * se abre con doble clic o con {@code java -jar}.
 */
public final class Launcher {

    private Launcher() {
    }

    public static void main(String[] args) {
        App.main(args);
    }
}
