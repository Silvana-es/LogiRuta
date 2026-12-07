package mx.logiruta.core;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Validaciones previas a produccion (reporte, seccion 10: checklist por plataforma).
 * Escrito en Java a proposito: demuestra la interoperabilidad Java/Kotlin dentro del
 * mismo proyecto de Android Studio y es una clase pura (facil de probar sin dispositivo).
 */
public final class ValidadorPublicacion {

    /** API objetivo minima que Google Play exige a apps nuevas desde el 31/08/2026. */
    public static final int TARGET_SDK_MINIMO = 36;

    private static final Pattern SEMVER =
            Pattern.compile("^\\d+\\.\\d+\\.\\d+(-[0-9A-Za-z.-]+)?$");

    private static final Set<String> SENSIBLES_APP_PUBLICA = new HashSet<>(Arrays.asList(
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.CAMERA",
            "android.permission.RECORD_AUDIO",
            "android.permission.READ_CONTACTS",
            "android.permission.READ_SMS"));

    private static final String BG_LOCATION = "android.permission.ACCESS_BACKGROUND_LOCATION";
    private static final String FGS_LOCATION = "android.permission.FOREGROUND_SERVICE_LOCATION";

    /** Resultado de un criterio de la checklist. */
    public static final class Resultado {
        public final String criterio;
        public final boolean aprobado;
        public final String detalle;

        Resultado(String criterio, boolean aprobado, String detalle) {
            this.criterio = criterio;
            this.aprobado = aprobado;
            this.detalle = detalle;
        }
    }

    private ValidadorPublicacion() { }

    /**
     * @param targetSdk                  targetSdkVersion del paquete
     * @param versionName                version semantica (MAJOR.MINOR.PATCH)
     * @param permisos                   permisos declarados en el manifiesto
     * @param appPublica                 true para LogiRuta Cliente, false para Conductor
     * @param politicaPrivacidadPublicada true si existe una URL publica de la politica
     */
    public static List<Resultado> validar(int targetSdk, String versionName, Set<String> permisos,
                                          boolean appPublica, boolean politicaPrivacidadPublicada) {
        List<Resultado> lista = new ArrayList<>();

        lista.add(new Resultado("API objetivo " + TARGET_SDK_MINIMO,
                targetSdk >= TARGET_SDK_MINIMO,
                "targetSdk actual: " + targetSdk));

        boolean semverOk = versionName != null && SEMVER.matcher(versionName).matches();
        lista.add(new Resultado("Versión semántica", semverOk, "versionName: " + versionName));

        boolean tieneBg = permisos.contains(BG_LOCATION);
        if (appPublica) {
            lista.add(new Resultado("Sin ubicación en segundo plano (app pública)", !tieneBg,
                    tieneBg ? "Declara ACCESS_BACKGROUND_LOCATION: aplicar minimización de datos"
                            : "No declara ACCESS_BACKGROUND_LOCATION"));

            List<String> sobrantes = new ArrayList<>();
            for (String p : permisos) {
                if (SENSIBLES_APP_PUBLICA.contains(p)) {
                    sobrantes.add(p.substring(p.lastIndexOf('.') + 1));
                }
            }
            lista.add(new Resultado("Solo permisos mínimos necesarios", sobrantes.isEmpty(),
                    sobrantes.isEmpty() ? "Sin permisos sensibles innecesarios"
                            : "Revisar: " + sobrantes));
        } else {
            boolean fgs = permisos.contains(FGS_LOCATION);
            lista.add(new Resultado("Ubicación en segundo plano con servicio en primer plano",
                    !tieneBg || fgs,
                    tieneBg ? (fgs ? "Declara FOREGROUND_SERVICE_LOCATION" : "Falta FOREGROUND_SERVICE_LOCATION")
                            : "No usa ubicación en segundo plano"));
        }

        lista.add(new Resultado("Política de privacidad publicada", politicaPrivacidadPublicada,
                politicaPrivacidadPublicada ? "URL pública configurada"
                        : "Configura logiruta.politicaUrl en gradle.properties"));

        return lista;
    }

    /** true solo si todos los criterios fueron aprobados. */
    public static boolean todoAprobado(List<Resultado> resultados) {
        for (Resultado r : resultados) {
            if (!r.aprobado) {
                return false;
            }
        }
        return !resultados.isEmpty();
    }
}
