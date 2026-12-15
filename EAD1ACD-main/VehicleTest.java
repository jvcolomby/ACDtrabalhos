public class VehicleTest {

    public static void main(String[] args) {

        Vehicle carro = new Vehicle(5, 15.0, 12.0);
        Truck caminhao = new Truck(3, 40.0, 8.0, 5000.0);
        OffRoad jipe = new OffRoad(4, 20.0, 10.0, 25.0);

        System.out.println(carro);
        System.out.println();
        System.out.println(caminhao);
        System.out.println();
        System.out.println(jipe);
        System.out.println();

        Vehicle[] frota = {carro, caminhao, jipe};

        for (int i = 0; i < frota.length; i++) {
            System.out.println(frota[i]);
            System.out.println("---");
        }

        caminhao.setCargoCap(6000.0);
        System.out.println("Capacidade de carga atualizada: " + caminhao.getCargoCap());
    }
}
