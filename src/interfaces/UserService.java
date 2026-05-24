package interfaces;

import classes.User;
import enums.UserType;

import java.math.BigDecimal;
import java.util.ArrayList;

public interface UserService {
    ArrayList<User> getAvailableDrivers();
    void addBalance(User user, BigDecimal amount);
    ArrayList<User> getUserByTypes(UserType userType);
}
