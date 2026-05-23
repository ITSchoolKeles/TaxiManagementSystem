package service;

import classes.Travel;
import enums.TravelStatus;
import interfaces.TravelService;
import utils.Database;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class TravelServiceImpl implements TravelService {
    private final ArrayList<Travel> travelsDb = Database.travelsDb;

    @Override
    public void create(Travel travel) {
        travel.setId(UUID.randomUUID());
        travel.setStartTime(LocalDateTime.now());
        travel.getDriver().setAvailable(false);
        travel.getTraveler().setAvailable(false);
        travelsDb.add(travel);
    }

    @Override
    public Travel getOngoingTravelByUserId(UUID userId) {
        for (Travel travel : travelsDb) {
            if (travel.getTraveler().getId().equals(userId) && travel.getStatus() == TravelStatus.IN_PROGRESS) {
                return travel;
            }
        }
        return null;
    }

    @Override
    public ArrayList<Travel> getTravelHistoryByUserId(UUID userId) {
        ArrayList<Travel> history = new ArrayList<>();
        for (Travel travel : travelsDb) {
            if (travel.getTraveler().getId().equals(userId) && travel.getStatus() != TravelStatus.IN_PROGRESS) {
                history.add(travel);
            }
        }
        return history;
    }

    @Override
    public void cancelTravel(UUID travelId) {
        for (Travel travel : travelsDb) {
            if (travel.getId().equals(travelId) && travel.getStatus() == TravelStatus.IN_PROGRESS) {

                long elapsedSeconds = java.time.Duration.between(travel.getStartTime(), java.time.LocalDateTime.now()).getSeconds();

                BigDecimal farePerSecond = travel.getDriver().getCar().getCarClass().getFarePerSecond();
                BigDecimal newTotalFare = farePerSecond.multiply(BigDecimal.valueOf(elapsedSeconds));

                travel.setTotalFare(newTotalFare);
                travel.setStatus(TravelStatus.CANCELED);

                processPayment(travel);

                travel.getDriver().setAvailable(true);
                travel.getTraveler().setAvailable(true);

                System.out.println("Sayohat bekor qilindi. Yo`l xaqqi: "+newTotalFare);
                return;
            }
        }
    }

    public void processPayment(Travel travel) {
        BigDecimal userBalance = travel.getTraveler().getBalance();
        BigDecimal fare = travel.getTotalFare();

        travel.getTraveler().setBalance(userBalance.subtract(fare));

        BigDecimal driverBalance = travel.getDriver().getBalance();
        travel.getDriver().setBalance(driverBalance.add(fare));

        System.out.println("Hisobdan "+fare+"miqdorda pul yechib olindi");
    }
}