public class RK4CircuitoRLC {

    static final double WD = Math.sqrt(0.96);

    public static double[] evaluarSistema(double t, double[] Y) {
        double y1 = Y[0];
        double y2 = Y[1];
        double dy1 = y2;
        double dy2 = -y1 - 0.4 * y2;
        return new double[]{dy1, dy2};
    }

    public static double[] sumaEscalada(double[] A, double factor, double[] B) {
        int n = A.length;
        double[] res = new double[n];
        for (int i = 0; i < n; i++) {
            res[i] = A[i] + factor * B[i];
        }
        return res;
    }

    public static double qExacta(double t) {
        return Math.exp(-0.2 * t) * (Math.cos(WD * t) + (0.2 / WD) * Math.sin(WD * t));
    }

    public static double ejecutar(double h, int nPuntos, boolean imprimir) {
        double[] Y = {1.0, 0.0};
        double t = 0.0;
        double errorMax = 0.0;

        if (imprimir) {
            System.out.println("n\t t_n\t y1 (Carga)\t y2 (Corr)\t q_exacta\t Error abs");
            System.out.println("---------------------------------------------------------------------");
            System.out.printf("%d\t %.2f\t %.6f\t %.6f\t %.6f\t %.2e\n",
                    0, t, Y[0], Y[1], qExacta(t), Math.abs(qExacta(t) - Y[0]));
        }

        for (int i = 0; i < nPuntos; i++) {
            double[] k1 = evaluarSistema(t, Y);
            double[] k2 = evaluarSistema(t + h / 2.0, sumaEscalada(Y, h / 2.0, k1));
            double[] k3 = evaluarSistema(t + h / 2.0, sumaEscalada(Y, h / 2.0, k2));
            double[] k4 = evaluarSistema(t + h, sumaEscalada(Y, h, k3));

            for (int j = 0; j < Y.length; j++) {
                Y[j] = Y[j] + (h / 6.0) * (k1[j] + 2 * k2[j] + 2 * k3[j] + k4[j]);
            }

            t += h;
            double exacta = qExacta(t);
            double error = Math.abs(exacta - Y[0]);
            if (error > errorMax) errorMax = error;

            if (imprimir) {
                System.out.printf("%d\t %.2f\t %.6f\t %.6f\t %.6f\t %.2e\n",
                        i + 1, t, Y[0], Y[1], exacta, error);
            }
        }
        return errorMax;
    }

    public static void main(String[] args) {
        int nPuntos = 25;

        ejecutar(0.2, nPuntos, true);

        double[] hs = {0.2, 0.1, 0.05};
        System.out.println("\nError maximo con 25 puntos:");
        System.out.println("h\t t_final\t Error maximo");
        for (double h : hs) {
            System.out.printf("%.2f\t %.2f\t\t %.2e\n", h, h * nPuntos, ejecutar(h, nPuntos, false));
        }
        System.out.println("\nError maximo en el mismo intervalo (t = 5):");
        System.out.println("h\t puntos\t Error maximo");
        for (double h : hs) {
            int n = (int) Math.round(5.0 / h);
            System.out.printf("%.2f\t %d\t %.2e\n", h, n, ejecutar(h, n, false));
        }
    }
}
