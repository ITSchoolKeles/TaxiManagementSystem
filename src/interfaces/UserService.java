package interfaces;

import classes.User;

import java.math.BigDecimal;
import java.util.ArrayList;

public interface UserService {
    ArrayList<User> getAvailableDrivers();
    void addBalance(User user, BigDecimal amount);
}
