package interfaces;

import classes.Travel;
import java.util.ArrayList;
import java.util.UUID;

public interface TravelService {
    void create(Travel travel);
    Travel getOngoingTravelByUserId(UUID userId);
    ArrayList<Travel> getTravelHistoryByUserId(UUID userId);
    ArrayList<Travel> getAllTravels();
    ArrayList<Travel> getTravelsByDriverId(UUID driverId);
    ArrayList<Travel> getDriversTravel();
    void cancelTravel(UUID travelId);
    void processPayment(Travel travel);
    void endTravel(UUID travelId);
}