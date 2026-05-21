package interfaces;

import classes.User;

import java.util.ArrayList;

public interface UserService {
    ArrayList<User> getAvailableDrivers();
}
