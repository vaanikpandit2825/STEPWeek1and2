package Week1and2;

import java.util.*;

class ParkingLot {

    enum Status { EMPTY, OCCUPIED, DELETED }

    class Spot {
        String plate;
        long entryTime;
        Status status;

        Spot() {
            status = Status.EMPTY;
        }
    }

    private Spot[] table;
    private int capacity;
    private int occupied = 0;
    private int totalProbes = 0;
    private int parkOperations = 0;
    private Map<Integer, Integer> hourlyCount = new HashMap<>();

    public ParkingLot(int capacity) {
        this.capacity = capacity;
        table = new Spot[capacity];
        for (int i = 0; i < capacity; i++) table[i] = new Spot();
    }

    private int hash(String plate) {
        return Math.abs(plate.hashCode()) % capacity;
    }

    public String parkVehicle(String plate) {
        int index = hash(plate);
        int probes = 0;

        while (probes < capacity) {
            int spot = (index + probes) % capacity;

            if (table[spot].status != Status.OCCUPIED) {
                table[spot].plate = plate;
                table[spot].entryTime = System.currentTimeMillis();
                table[spot].status = Status.OCCUPIED;

                occupied++;
                totalProbes += probes;
                parkOperations++;

                int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
                hourlyCount.merge(hour, 1, Integer::sum);

                return "Assigned spot #" + spot + " (" + probes + " probes)";
            }
            probes++;
        }

        return "Parking Full";
    }

    public String exitVehicle(String plate) {
        int index = hash(plate);
        int probes = 0;

        while (probes < capacity) {
            int spot = (index + probes) % capacity;

            if (table[spot].status == Status.EMPTY) break;

            if (table[spot].status == Status.OCCUPIED && plate.equals(table[spot].plate)) {
                long duration = System.currentTimeMillis() - table[spot].entryTime;
                table[spot].status = Status.DELETED;
                occupied--;

                double hours = duration / 3600000.0;
                double fee = hours * 5.5;

                return "Spot #" + spot + " freed, Duration: " + hours + "h, Fee: $" + fee;
            }
            probes++;
        }

        return "Vehicle not found";
    }

    public String getStatistics() {
        double occupancyRate = (occupied * 100.0) / capacity;
        double avgProbes = parkOperations == 0 ? 0 : (double) totalProbes / parkOperations;

        int peakHour = -1;
        int max = 0;

        for (Map.Entry<Integer, Integer> e : hourlyCount.entrySet()) {
            if (e.getValue() > max) {
                max = e.getValue();
                peakHour = e.getKey();
            }
        }

        return "Occupancy: " + occupancyRate + "%, Avg Probes: " + avgProbes +
                ", Peak Hour: " + peakHour + "-" + (peakHour + 1);
    }

    public static void main(String[] args) {
        ParkingLot lot = new ParkingLot(500);

        System.out.println(lot.parkVehicle("ABC-1234"));
        System.out.println(lot.parkVehicle("ABC-1235"));
        System.out.println(lot.parkVehicle("XYZ-9999"));

        System.out.println(lot.exitVehicle("ABC-1234"));

        System.out.println(lot.getStatistics());
    }
}
