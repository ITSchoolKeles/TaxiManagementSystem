package service;

import classes.Travel;
import interfaces.TravelService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

public class TravelServiceImpl implements TravelService {
    private final ArrayList<Travel> travelsDb = new ArrayList<>();
    @Override
    public void create(Travel travel) {
        travel.setId(UUID.randomUUID());
        travel.setStartTime(LocalDateTime.now());
        travel.getDriver().setAvailable(false);
        travel.getTraveler().setAvailable(false);
        travelsDb.add(travel);
    }
}
