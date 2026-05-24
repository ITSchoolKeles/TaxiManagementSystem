package service;

import classes.User;
import enums.Car;
import enums.UserType;
import exceptions.InvalidInputException;
import interfaces.UserService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

public class UserServiceImpl  implements UserService {
    private final ArrayList<User> userDb = new ArrayList<>();

    {
        User driverFirst = new User(
                UUID.randomUUID(),
                "Daniel Taxi",
                "+998901111111",
                BigDecimal.ZERO,
                UserType.DRIVER,
                Car.COBALT,
                "ea1202"
        );
        User driverSecond = new User(
                UUID.randomUUID(),
                "John Taxi",
                "+998901111112",
                BigDecimal.ZERO,
                UserType.DRIVER,
                Car.JENTRA,
                "ea1202"
        );
        userDb.add(driverFirst);
        userDb.add(driverSecond);

    }
    @Override
    public ArrayList<User> getAvailableDrivers() {
        ArrayList<User> availableDrivers = new ArrayList<>();
        for (User user : userDb) {
            if(user.getUserType() == UserType.DRIVER && user.isAvailable()){
                availableDrivers.add(user);
            }
        }
        return availableDrivers;
    }

    @Override
    public void addBalance(User user, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidInputException("Kiritilgan summa 0 dan katta bo'lishi kerak.");
        }

        BigDecimal currentBalance = user.getBalance();
        user.setBalance(currentBalance.add(amount));
    }

    @Override
    public ArrayList<User> getUserByTypes(UserType userType) {
        ArrayList<User> usersByType = new ArrayList<>();
        for (User user : userDb) {
            if(user.getUserType().equals(userType)){
                usersByType.add(user);
            }
        }
        return usersByType;
    }

}
