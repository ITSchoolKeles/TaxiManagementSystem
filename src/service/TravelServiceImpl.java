package service;

import classes.Travel;
import enums.TravelStatus;
import exceptions.DataNotFound;
import exceptions.InsufficientFundException;
import exceptions.InvalidInputException;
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
            if ((travel.getTraveler().getId().equals(userId) || travel.getDriver().getId().equals(userId)) && travel.getStatus() == TravelStatus.IN_PROGRESS) {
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
    public ArrayList<Travel> getAllTravels() {
        ArrayList<Travel> allTravels = new ArrayList<>();
        for(Travel travel : travelsDb) {
            if(!travel.getStatus().equals(TravelStatus.IN_PROGRESS)) {
                allTravels.add(travel);
            }
        }
        return allTravels;
    }

    @Override
    public ArrayList<Travel> getTravelsByDriverId(UUID driverId) {
        ArrayList<Travel> driverTravels = new ArrayList<>();

        for (Travel travel : travelsDb) {
            if(travel.getDriver().getId().equals(driverId) && travel.getStatus() != TravelStatus.IN_PROGRESS) {
                driverTravels.add(travel);
            }
        }
        return driverTravels;
    }

    @Override
    public ArrayList<Travel> getDriversTravel() {
        ArrayList<Travel> allDriverTravels = new ArrayList<>();
        for (Travel travel : travelsDb) {
            if (travel.getStatus() != TravelStatus.IN_PROGRESS)
                allDriverTravels.add(travel);
        }
        return allDriverTravels;
    }

    @Override
    public void cancelTravel(UUID travelId) {
        for (Travel travel : travelsDb) {
            if (travel.getId().equals(travelId) && travel.getStatus() == TravelStatus.IN_PROGRESS) {
                travel.setStatus(TravelStatus.CANCELED);
                travel.getDriver().setAvailable(true);
                travel.getTraveler().setAvailable(true);
                return;
            }
        }
    }

    public void processPayment(Travel travel) {
        BigDecimal userBalance = travel.getTraveler().getBalance();
        BigDecimal fare = travel.getTotalFare();
        if(userBalance.compareTo(fare) < 0){
            throw new InsufficientFundException("Yetarli mablag' mavjud emas. Sayohat bekor qilindi.");
        }
        travel.getTraveler().setBalance(userBalance.subtract(fare));

        BigDecimal driverBalance = travel.getDriver().getBalance();
        travel.getDriver().setBalance(driverBalance.add(fare));

        System.out.println("Hisobdan "+fare+"miqdorda pul yechib olindi");
    }

    @Override
    public void endTravel(UUID travelId) {
        // UUID bilan topamiz va statusni IN_PROGRESS
          Travel travel = null;
        for (Travel t : travelsDb) {
            if(t.getId().equals(travelId)) {
                travel = t;
            }
        }
        if(travel == null) {
            throw new DataNotFound("Bunday id li  sayohat mavjud emas");
        }
        if(travel.getStatus() != TravelStatus.IN_PROGRESS){
            throw new InvalidInputException("Bu sayohat allaqachon tugatilgan yoki bekor qilingan");
        }

        long elapsedSeconds = java.time.Duration.between(travel.getStartTime(), java.time.LocalDateTime.now()).getSeconds();

        BigDecimal farePerSecond = travel.getDriver().getCar().getCarClass().getFarePerSecond();
        BigDecimal newTotalFare = farePerSecond.multiply(BigDecimal.valueOf(elapsedSeconds));
        //  Charge qilmaymiz end time bo'lmaydi
        travel.setTotalFare(newTotalFare);
        travel.setStatus(TravelStatus.SUCCESSFUL);

      try {
          processPayment(travel);
      }catch (InsufficientFundException e){
           travel.setStatus(TravelStatus.CANCELED);
           throw e;
      }finally {
          travel.getDriver().setAvailable(true);
          travel.getTraveler().setAvailable(true);
      }



        // calculate end time va total fate process payment
    }
}