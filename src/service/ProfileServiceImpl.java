package service;

import classes.User;
import enums.UserType;
import interfaces.ProfileService;
import utils.Database;
import interfaces.UserService;
import java.math.BigDecimal;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ProfileServiceImpl implements ProfileService {
    private final ArrayList<User> usersDb = Database.usersDb;
    private final UserService userService = new UserServiceImpl();


    @Override
    public void showProfile(UUID userUUID) {
        for (User user : usersDb) {
            if (user.getId().equals(userUUID)) {
                switch (user.getUserType()) {
                    case USER, ADMIN -> System.out.println("Ism familya: "+user.getFullName()+" - Tel: "+user.getPhoneNumber()+" - Parol: "+user.getPassword());
                    case DRIVER -> System.out.println("Ism familya: "+user.getFullName()+" - Tel: "+user.getPhoneNumber()+" - Parol: "+user.getPassword()+" - Mashina: "+user.getCar());
                }
            }
        }
    }

    @Override
    public void editProfile(UUID userId, String fieldName, String yangiMalumot) {
        for (User user : usersDb) {
            if (user.getId().equals(userId)) {
                if (fieldName.equals("Ism-familiya")) {
                    user.setFullName(yangiMalumot);
                }else if (fieldName.equals("Telefon raqam")) {
                    user.setPhoneNumber(yangiMalumot);
                }else if (fieldName.equals("Parol")) {
                    user.setPassword(yangiMalumot);
                } else if (fieldName.equals("Mashina")) {
                    user.setCar(enums.Car.valueOf(yangiMalumot));
                }
                System.out.println("Ma'lumotlar muvaffaqiyatli yangilandi!");
                return;
            }
        }
    }
}