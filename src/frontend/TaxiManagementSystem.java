package frontend;

import classes.City;
import classes.Region;
import classes.Travel;
import classes.User;
import enums.Car;
import enums.TravelStatus;
import enums.UserType;
import exceptions.*;
import interfaces.*;
import service.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class TaxiManagementSystem {
    private static final Scanner numberScanner = new Scanner(System.in);
    private static final Scanner textScanner = new Scanner(System.in);
    private static final AuthService authService = new AuthServiceImpl();
    private static final RegionService regionService = new RegionServiceImpl();
    private static final CityService cityService = new CityServiceImpl();
    private static final UserService userService = new UserServiceImpl();
    private static final TravelService travelService = new TravelServiceImpl();
    private static User currentUser = null;

    public static void main(String[] args) {



        while (true) {
            displayAuthentificationMenus();
            int menuNumber = getMenuNumberInSafeWay("Menu raqamini kiriting");
            switch (menuNumber) {
                case 1 -> login();
                case 2 -> register();
                case 3 -> System.exit(0);
            }
        }

    }

    public static void login() {
        System.out.println("------------------------------------------");
        System.out.println("Bu login sahifasi");
        System.out.println("------------------------------------------");

        // phone Number va paroll

        System.out.print("Telefon raqamingizni kiriting -> ");
        String phoneNumber = textScanner.nextLine();

        System.out.print("Parolni kiriting -> ");
        String password = textScanner.nextLine();

        try {
            currentUser = authService.login(phoneNumber, password);
        } catch (InvalidInputException | LoginException e) {
            System.err.println(e.getMessage());
            return;
        }
        System.out.println("Login muvaffaqqiyatli amalga oshirildi");

        switch (currentUser.getUserType()) {
            case ADMIN -> adminDashboard();
            case USER -> userDashboard();
            case DRIVER -> driverDashboard();
        }
    }

    private static void userDashboard() {
        displayUserDashboardMenu();
    }

    public static void displayUserDashboardMenu() {
        boolean isInDashboard = true;
        while (isInDashboard) {
            System.out.println("------------------------------------------");
            System.out.println("|       User Dashboard menusiga xushkelibsiz       |");
            System.out.println("------------------------------------------");

            System.out.println("1. Sayohat qilish");
            System.out.println("2. Sayohat tarixi"); //task 1 IN PROGRESS
            System.out.println("3. Davom etaydigan sayohatlar"); //task 2 INPROGRESS
            System.out.println("4. Balansni boshqarish");
            System.out.println("5. Profil");
            System.out.println("0. Ortqa qaytish");
            System.out.println();

            int userMenuNumber = getMenuNumberInSafeWay("User dashboard menu raqamini kiriting");

            switch (userMenuNumber) {
                case 1 -> travel();
                case 2 -> travelHistory();
                case 3 -> ongoingTravel();
                case 4 -> balanceManagement();
                case 5 -> profile();
                case 0 -> {
                    isInDashboard = false;
                }
            }
        }

    }

    private static void balanceManagement() {
        boolean isInBalance = true;
        while (isInBalance) {
            balanceManagementDhasboard();
            int balanceMenuNumber = getMenuNumberInSafeWay("Balance management menu raqamini kiriting");
            switch (balanceMenuNumber) {
                case 1 -> showBalance();
                case 2 -> {
                    if (currentUser.getUserType().equals(UserType.USER))    addBalance();
                    else if(currentUser.getUserType().equals(UserType.DRIVER)) reportBalance();
                }
                case 0 -> { // case 3 qilingan ekan konsolda esa 0 so`ralgan
                    isInBalance = false;
                }
            }
        }

    }

    private static void reportBalance() {
        ArrayList<Travel> travelsByDriverId = travelService.getTravelsByDriverId(currentUser.getId());
        if (travelsByDriverId.isEmpty()) {
            System.out.println("Hozirga qadar sayohatlaringiz mavjud emas");
            return;
        }
        BigDecimal totalEarnings = BigDecimal.ZERO;
        for (Travel travel : travelsByDriverId) {
            System.out.println(travel.getFrom().getName() + " -> " + travel.getTo().getName() + " | Yo'lovchi: " + travel.getTraveler().getFullName()
             + "Narx: " + travel.getTotalFare() + " Davomiylik " + Duration.between(travel.getStartTime(), travel.getEndTime()).getSeconds() + " sekund");
            totalEarnings = totalEarnings.add(travel.getTotalFare());
        }
        System.out.println("------------------------------");
        System.out.println("Jami daromadingiz: " + totalEarnings);
    }

    private static void addBalance() {
        System.out.println("------------------------------------------");
        System.out.print("Hisobingizni to'ldirmoqchi bo'lgan summani kiriting -> ");
        double balanceNumber = numberScanner.nextDouble();

        try {
            BigDecimal summa = new BigDecimal(balanceNumber);

            userService.addBalance(currentUser, summa);
            System.out.println();
            System.out.println("Hisobingiz muvaffaqiyatli to'ldirildi!");
            System.out.println("Hozir hisobingizda: "+currentUser.getBalance()+" pul bor");
        } catch (InvalidInputException e) {
            System.err.println(e.getMessage());
        }
    }

    private static void showBalance() {
        System.out.println("------------------------------------------");
        System.out.println();
        System.out.println("Hisobingizda: "+currentUser.getBalance()+" pul bor");
        System.out.println();
    }

    private static void balanceManagementDhasboard() {
        System.out.println("------------------------------------------");
        System.out.println("|       Balansni boshqarish menusi       |");
        System.out.println("------------------------------------------");
        System.out.println();
        System.out.println("1. Balansni ko`rish");
        System.out.println("2. Balansni to`ldirish");
        System.out.println("3. Orqaga qaytish");
        System.out.println();
    }

    private static void displayOngoingTravelMenu() {
        System.out.println("------------------------------------------");
        System.out.println("|     DAVOM ETAYOTGAN SAYOHAT MENUSI     |");
        System.out.println("------------------------------------------");
        System.out.println();
        System.out.println("1. Sayohat ma'lumotlarini ko'rish");
        System.out.println("2. Sayohatni tugatish");
        System.out.println("3. Sayohatni bekor qilish");
        System.out.println("0. Orqaga qaytish");
        System.out.println();
    }

    private static void ongoingTravel() {
        Travel currentTravel = travelService.getOngoingTravelByUserId(currentUser.getId());

        if (currentTravel == null) {
            System.out.println("Hozirda davom etayotgan sayohatingiz mavjud emas");
            return;
        }

        boolean isOngoingActive = true;
        while (isOngoingActive) {
            displayOngoingTravelMenu();
            int choice = getMenuNumberInSafeWay("ongoing travel menu raqamini tanlang");

            switch (choice) {
                case 1 -> showTravelDetails(currentTravel);
                case 2->{
                    endTravel(currentTravel.getId());
                    isOngoingActive = false;
                }
                case 3 -> {
                    travelService.cancelTravel(currentTravel.getId());
                    System.out.println("Sayohat bekor qilindi");
                    isOngoingActive = false;
                }
                case 0 -> isOngoingActive = false;
            }
        }
    }

    private static void endTravel(UUID currentTravelId) {
        try{
            travelService.endTravel(currentTravelId);
        }catch (InsufficientFundException e){
            System.err.println(e.getMessage());
            return;
        }
         System.out.println("Sayohat muvaffaqqiyatli yakunlandi");
    }

    private static void showTravelDetails(Travel travel) {
        System.out.println("------------------------------------------");
        System.out.println("Yo'nalish: "+travel.getFrom().getName()+" -> "+travel.getTo().getName());
        System.out.println("Haydovchi: "+travel.getDriver().getFullName());
        long duration = Duration.between(travel.getStartTime(), LocalDateTime.now()).getSeconds();
        System.out.println("Hozirgacha sayohat davomiyligi: " + duration);
        System.out.println("Har sekund uchun narx: " + travel.getDriver().getCar().getCarClass().getFarePerSecond());
        System.out.println("------------------------------------------");
    }

    private static void travel() {
        if(!currentUser.isAvailable()){
            System.out.println("Sizda davom etayotgan sayohat mavjud, yangi sayohat boshlash uchun avvalgi sayohatni yakunlashingiz kerak");
            return;
        }
        // Regionni tanlashi kerak

        Region region = getRegion();

        ArrayList<City> regionCities = region.getCities();

        // Shu regiondan qaysi shaharda ekanligini tanlash
        for (int i = 0; i < regionCities.size(); i++) {
            System.out.println((i + 1) + ". " + regionCities.get(i).getName());
        }
        int fromCityNumber = getMenuNumberInSafeWay("Turgan shaharni tanlang: ");
        City fromCity = regionCities.get(fromCityNumber - 1);

        // Qaysi shaharga borishni tanlash

        int index = 0;
        for (int i = 0; i < regionCities.size(); i++) {
            if (!regionCities.get(i).getName().equals(fromCity.getName())) {
                System.out.println((index + 1) + ". " + regionCities.get(i).getName());
                index++;
            }
        }
        // 0.Chilonzor
        // 1.Olmozor

        // 1 -2 = -1
        int toCityNumber = getMenuNumberInSafeWay("Boraydigan shaharni tanlang: ");
        City toCity = regionCities.get(toCityNumber);

        // Available bo'lgan driverni tanlash
        ArrayList<User> availableDrivers = userService.getAvailableDrivers();
        for(int i = 0; i < availableDrivers.size(); i++){
            System.out.println((i + 1) + ". " + availableDrivers.get(i).getFullName() + " - " + availableDrivers.get(i).getCar() + " - " + availableDrivers.get(i).getCar().getCarClass());
        }
        int choosenDriverNumber = getMenuNumberInSafeWay("Bo'sh bo'lgan haydovchini birini tanlang: ");
         User chosenDriver = availableDrivers.get(choosenDriverNumber - 1);


        // Narxni hisoblash
        BigDecimal farePerSecond = chosenDriver.getCar().getCarClass().getFarePerSecond();

         // Travel yaratish
        Travel newTravel = new Travel();
        newTravel.setFrom(fromCity);
        newTravel.setTo(toCity);
        newTravel.setDriver(chosenDriver);
        newTravel.setTraveler(currentUser);
        newTravel.setStatus(TravelStatus.IN_PROGRESS);

        travelService.create(newTravel);

    }

    private static void driverDashboard() {
      boolean isBack = true;
      while(isBack){
          displayDriverDashboardMenu();
          int getDriverDashboardMenuNumber = getMenuNumberInSafeWay("Driver dashboard menu raqamini kiriting: ");
          switch (getDriverDashboardMenuNumber) {
              case 1 -> {
                    ongoingTravel();
              }
              case 2 -> {
                  driverHistory();
              }
              case 3 -> {
                  balanceManagement();
              }
              case 4 -> {
                  profile();
              }
              case 0 -> {
                    isBack = false;
              }
          }
      }

    }
    public static void displayDriverDashboardMenu(){
        System.out.println("------------------------------------------");
        System.out.println("|       Driver Dashboard menusiga xushkelibsiz       |");
        System.out.println("------------------------------------------");

        System.out.println("1. Davom etayotgan sayohatlar");
        System.out.println("2. Sayohat tarixi"); //task 1 IN PROGRESS
        System.out.println("3. Balansni boshqarish va hisobot"); //task 2 INPROGRESS
        System.out.println("4. Profil");
        System.out.println("0. Ortqa qaytish");
        System.out.println();
    }

    public static void register() {
        System.out.println("------------------------------------------");
        System.out.println("|     Bu ro'yxatdan o'tish sahifasi      |");
        System.out.println("------------------------------------------");
        System.out.println();
        System.out.println("1.USER");
        System.out.println("2.DRIVER");
        System.out.println("3.Asosiy menuga qaytish");
        System.out.println();
        int roleMenuNumber = getMenuNumberInSafeWay("Role ni tanlang");

        switch (roleMenuNumber) {
            case 1 -> registerUser();
            case 2 -> registerDriver();
            case 3 -> {
                return;
            }
        }
    }

    private static void registerUser() {
        System.out.println("-------------------------------------------");
        System.out.println("|  Bu userni ro'yxatdan o'tkazish menusi  |");
        System.out.println("-------------------------------------------");
        // USER --> fullName, phoneNumber,password

        System.out.println();
        System.out.print("To'liq ismingizni kiriting -> ");
        String fullName = textScanner.nextLine();

        System.out.print("Telefon raqamingizni kiriting -> ");
        String phoneNumber = textScanner.nextLine();

        System.out.print("Parolni kiriting (kamida 6 ta bolishi kerak)");
        String password = textScanner.nextLine();

        User newUser = new User();
        newUser.setFullName(fullName);
        newUser.setPhoneNumber(phoneNumber);
        newUser.setUserType(UserType.USER);
        newUser.setBalance(BigDecimal.valueOf(10000000));
        newUser.setPassword(password);

        try {
            currentUser = authService.register(newUser);
        } catch (InvalidInputException | DataAlreadyException e) {
            System.err.println(e.getMessage());
            return;
        }
        System.out.println("Registratsiya muvaffaqqiyatli tugadi");


    }

    public static void registerDriver() {
        System.out.println("-------------------------------------------");
        System.out.println("|  Bu driverni ro'yxatdan o'tkasiz menusi |");
        System.out.println("-------------------------------------------");
        System.out.println();

        System.out.print("To'liq ismingizni kiriting -> ");
        String fullName = textScanner.nextLine();

        System.out.print("Telefon raqamingizni kiriting -> ");
        String phoneNumber = textScanner.nextLine();

        System.out.print("Parolni kiriting (kamida 6 ta bolishi kerak)");
        String password = textScanner.nextLine();


        // Car tanlash

        Car driverCar = chooseCar();

        User newDriver = new User();
        newDriver.setFullName(fullName);
        newDriver.setPhoneNumber(phoneNumber);
        newDriver.setUserType(UserType.DRIVER);
        newDriver.setBalance(BigDecimal.valueOf(0));
        newDriver.setPassword(password);
        newDriver.setCar(driverCar);
        try {
            currentUser = authService.register(newDriver);
        } catch (InvalidInputException | DataAlreadyException e) {
            System.err.println(e.getMessage());
            return;
        }
        System.out.println("-------------------------------------------");
        System.out.println("|  Registratsiya muvaffaqqiyatli tugadi   |");
        System.out.println("-------------------------------------------");
        System.out.println();

        // USerni register pagei bilan bir xil bo'ladi va faqat car tanlash qoshimcha menu qoshiladi
    }

    public static void displayAuthentificationMenus() {
        System.out.println("Bizning taksi loyihamizga xush kelibsiz");
        System.out.println("-------------------------------------------");
        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");
        System.out.println();
    }

    private static int getMenuNumber(String message) {

        int menuNumber;
        try {
            Thread.sleep(500);
            System.out.print(message + " => ");
            menuNumber = numberScanner.nextInt();
        } catch (InputMismatchException e) {
            throw new FormatException("Iltimos raqam kiriting");
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return menuNumber;
    }

    private static int getMenuNumberInSafeWay(String message) {
        boolean isFormatException = true;
        int menuNumber = 0;
        while (isFormatException) {
            try {
                menuNumber = getMenuNumber(message);
                isFormatException = false;
            } catch (FormatException e) {
                numberScanner.next();
                System.err.println(e.getMessage());
            }
        }
        return menuNumber;
    }

    public static Car chooseCar() {
        Car[] cars = Car.values();
        for (int i = 0; i < cars.length; i++) {
            System.out.println((i + 1) + ". " + cars[i]);
        }
        int chooseYourCar = getMenuNumber("Choose your car ");
        return cars[chooseYourCar - 1];
    }

    public static void adminDashboard() {
        boolean isBack = true;
        while (isBack) {
            displayAdminDashboard();
            int adminMenuNumber = getMenuNumberInSafeWay("Admin menu raqam kiriting");
            switch (adminMenuNumber) {
                case 1 -> regionAndCity();
                case 2 -> allUsers();
                case 3 -> travelHistory();
                case 4 -> driverHistory();
                case 5 -> userHistory();
                case 6 -> profile();
                case 0 -> {
                    isBack = false;
                    return;
                }
            }
        }


    }

    private static void displayAdminDashboard() {
        System.out.println("-------------------------------------------");
        System.out.println("|       Admin menusiga xushkelibsiz       |");
        System.out.println("-------------------------------------------");
        System.out.println();
        System.out.println("1. Region and City");
        System.out.println("2. All users");
        System.out.println("3. Travel history");
        System.out.println("4. Driver history");
        System.out.println("5. User history");
        System.out.println("6. Profile");
        System.out.println("0. Back");
        System.out.println();
    }

    private static void profile() {
        boolean isProfile = true;
        while (isProfile) {
            displayProfile();
            int profileNumber = getMenuNumberInSafeWay("Profile menu raqamini kiriting");

            switch (profileNumber){
                case 1 -> showProfile();
                case 2 -> editProfile();
                case 0 -> isProfile = false;
            }
        }
    }

    private static void editProfile() {
        ArrayList<String> info = new ArrayList<>();
        info.add("Ism-familiya");
        info.add("Telefon raqam");
        info.add("Parol");
        if (currentUser.getUserType() == UserType.DRIVER) {
            info.add("Mashina");
        }

        System.out.println("------------------------------------------");
        System.out.println("         Profile malumotlaringiz");
        System.out.println("------------------------------------------");
        for (int i = 0; i < info.size(); i++) {
            System.out.println((i + 1) + ". " + info.get(i));
        }
        System.out.println("------------------------------------------");

        int choice = getMenuNumberInSafeWay("O'zgartirmoqchi bo'lgan menu raqamini kiriting");
        if (choice < 1 || choice > info.size()) {
            System.out.println("Noto'g'ri tanlov!");
            return;
        }

        String infoName = info.get(choice - 1);
        String yangiMalumot = "";

        if (infoName.equals("Mashina")) {
            Car car = chooseCar();
            yangiMalumot = car.name();
        } else {
            System.out.print("Yangi " + infoName + " kiriting -> ");
            yangiMalumot = textScanner.nextLine();
        }

        boolean isUpdated = userService.editProfile(currentUser.getId(), infoName, yangiMalumot);

        if (isUpdated) {
            System.out.println("Ma'lumotlar muvaffaqiyatli yangilandi");
        } else {
            System.out.println("Xatolik yuz berdi: Ma'lumot yangilanmadi");
        }
    }

    private static void showProfile() {
        User user = userService.showProfile(currentUser.getId());

        if (user == null) {
            System.out.println("Foydalanuvchi topilmadi.");
            return;
        }

        System.out.println("------------------------------------------");
        System.out.println("|             PROFIL MA'LUMOTI           |");
        System.out.println("------------------------------------------");
        System.out.println("Ism familya: " + user.getFullName());
        System.out.println("Tel: " + user.getPhoneNumber());
        System.out.println("Parol: " + user.getPassword());

        if (user.getUserType() == UserType.DRIVER) {
            System.out.println("Mashina: " + user.getCar());
        }
        System.out.println("------------------------------------------");
    }

    private static void displayProfile() {
        System.out.println("------------------------------------------");
        System.out.println("|           Profile Dashboard            |");
        System.out.println("------------------------------------------");
        System.out.println();
        System.out.println("1. Profilni ko`rish");
        System.out.println("2. Profilni o`zgartirish");
        System.out.println("0. orqaga qaytish");
        System.out.println();
    }

    private static void userHistory() {
        ArrayList<User> users = authService.getUsers();

        if (users.isEmpty()) {
            System.out.println("Tizimda foydalanuvchi yoki haydovchi yo'q");
            return;
        }
        System.out.println("---  Barcha Userlar ---");
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            System.out.println((i + 1) + ". "+u.getFullName()+" (Tel: " + u.getPhoneNumber() + ")");
        }
        System.out.println("---------------------------------");
        int choiceHistory = getMenuNumberInSafeWay("Tarixni ko'rish uchun raqam tanlang");
        User sUser = users.get(choiceHistory -1);
        ArrayList<Travel> history = travelService.getTravelHistoryByUserId(sUser.getId());

        System.out.println("=================================================================");
        System.out.println("   "+sUser.getFullName()+" ning sayohatlar tarixi:");
        System.out.println("=================================================================");

        if (history.isEmpty()) {
            System.out.println("Ushbu foydalanuvchi hali biror marta sayohat qilmagan.");
            System.out.println("=================================================================");
            return;
        }

        for (int i = 0; i < history.size(); i++) {
            Travel travel = history.get(i);
            System.out.println((i + 1) + ". Yo'nalish: " + travel.getFrom().getName() + " -> " + travel.getTo().getName());
            System.out.println("   Driver: " + travel.getDriver().getFullName() + " (" + travel.getDriver().getCar() + ")");
            System.out.println("   Yo'lovchi: " + travel.getTraveler().getFullName());
            System.out.println("   Yo'l haqi: " + travel.getTotalFare());
            System.out.println("   Holati: " + travel.getStatus());
            System.out.println("-----------------------------------------------------------------");
        }
    }

    private static void travelHistory() {
        System.out.println("------------------------------------------");
        System.out.println("|           SAYOHATLAR TARIXI            |");
        System.out.println("------------------------------------------");

        // INPROGRESS bo'lmagan barcha sayohatlar
        ArrayList<Travel> allTravels = null;
        switch (currentUser.getUserType()) {
            case ADMIN -> allTravels = travelService.getAllTravels();
            case USER -> allTravels = travelService.getTravelHistoryByUserId(currentUser.getId());

        }
        if(allTravels != null && allTravels.isEmpty()){
            System.out.println("Hozirga qadar tugallangan sayohatlar mavjud emas");
            return;
        }
        displayTravels(allTravels);

    }

    private static void allUsers() {
        System.out.println("-------------------------------------------");
        System.out.println("|        Barcha foydalanuvchilar          |");
        System.out.println("-------------------------------------------");
        System.out.println();

        ArrayList<User> users = authService.getUsers();

        for (User user : users) {
            System.out.println(user);
            System.out.println("------------------------------------------------------------------------------------------------------------------------------");
        }
        System.out.println();
    }

    private static void driverHistory() {
        if(currentUser.getUserType().equals(UserType.ADMIN)){
            ArrayList<User> getAllDrivers = userService.getUserByTypes(UserType.DRIVER);

            for (int i = 0; i < getAllDrivers.size(); i++) {
                System.out.println((i + 1) + ". " + getAllDrivers.get(i).getFullName() + " - " + getAllDrivers.get(i).getCar());
            }
            int getDriver = getMenuNumberInSafeWay("Driverlar orasidan birini tanlang: ");
            User driver = getAllDrivers.get(getDriver -1);

            ArrayList<Travel> travelsByDriverId = travelService.getTravelsByDriverId(driver.getId());
            if (travelsByDriverId.isEmpty()) {
                System.out.println("Hozirga qadar tugallangan sayohatlar mavjud emas");
            } else {
                displayTravels(travelsByDriverId);
            }
            // Tanlaydi
        }
        else if(currentUser.getUserType().equals(UserType.DRIVER)){
            ArrayList<Travel> travelsByDriverId = travelService.getTravelsByDriverId(currentUser.getId());
            if (travelsByDriverId.isEmpty()) {
                System.out.println("Hozirga qadar tugallangan sayohatlar mavjud emas");
            } else {
                displayTravels(travelsByDriverId);
            }
        }
    }

    private static void displayTravels(ArrayList<Travel> travelsByDriverId) {
        for (int i = 0; i < travelsByDriverId.size(); i++) {
            System.out.println((i + 1) + ". " + travelsByDriverId.get(i).getFrom().getName() + " -> " +
                    travelsByDriverId.get(i).getTo().getName() + " | Haydovchi: " + travelsByDriverId.get(i).getDriver().getFullName() +
                    " | Yo'lovchi: " + travelsByDriverId.get(i).getTraveler().getFullName() + " | Holat: " + travelsByDriverId.get(i).getStatus() +
                    " | Narx: " + travelsByDriverId.get(i).getTotalFare());
        }
    }

    private static void regionAndCity() {
        boolean isBack = true;
        while (isBack) {
            displayRegionAndCityMenu();
            int getRegionMenuNumber = getMenuNumberInSafeWay("Region va City menulardan birini tanlang: ");
            switch (getRegionMenuNumber) {
                case 1 -> allRegions();
                case 2 -> addRegion();
                case 3 -> addCity();
                case 4 -> editRegion();
                case 5 -> editCity();
                case 0 -> {
                    isBack = false;
                    return;
                }

            }
        }
    }

    private static void editCity() {
        ArrayList<City> allCities = cityService.getCities();

        for (int i = 0; i < allCities.size(); i++) {
            System.out.println((i + 1) + "." + allCities.get(i).getRegion().getName() + "---" + allCities.get(i).getName());
        }
        int cityNumber = getMenuNumberInSafeWay("Tegishli shaharlardan birini tanlang: ");
        City city = allCities.get(cityNumber - 1);

        System.out.print("Yangi shahar nomini kiriting -> ");
        String updatedCityName = textScanner.nextLine();

        if (updatedCityName.equalsIgnoreCase(city.getName())) {
            return;
        }
        try {
            cityService.editCity(city.getId(), updatedCityName);
        } catch (DataNotFound | DataAlreadyException | InvalidInputException e) {
            System.err.println(e.getMessage());
            return;
        }
        System.out.println("Shahar nomi muvaffaqqiyatli saqlanidi");


    }

    private static void editRegion() {
        Region region = getRegion();
        System.out.print("Yangi region nomini kiriting -> ");
        String updatedName = textScanner.nextLine();

        if (updatedName.equalsIgnoreCase(region.getName())) {
            return;
        }
        try {
            regionService.editRegion(region.getId(), updatedName);
        } catch (DataAlreadyException | DataNotFound | InvalidInputException e) {
            System.err.println(e.getMessage());
            return;
        }
        System.out.println("Region nomi muvaffaqqiyatli saqlanidi");
    }

    private static Region getRegion() {
        ArrayList<Region> allRegions = regionService.getAllRegions();
        for (int i = 0; i < allRegions.size(); i++) {
            System.out.println((i + 1) + ". " + allRegions.get(i).getName());
        }
        int regionNumber = getMenuNumberInSafeWay("Tegishli regionlardan birini tanlang: ");
        return allRegions.get(regionNumber - 1);
    }

    private static void addCity() {
        // City qo'shish
// Region tanlashni
// City qo'shish
// City Serice bilan boglaymiz

        // Regionlarni ko'rsatish
        Region region = getRegion();

        System.out.print("Yangi shahar nomini kiriting -> ");
        String cityName = textScanner.nextLine();


        City newCity = new City();
        newCity.setName(cityName);
        newCity.setRegion(region);


        try {
            cityService.addCity(newCity);
        } catch (InvalidInputException | DataAlreadyException e) {
            System.err.println(e.getMessage());
            return;
        }
        ;
        System.out.println("Yangi shahar muvaffaqiyatli qo'shildi!");


    }

    private static void addRegion() {
        System.out.println("Region qo'shish menusi");
        System.out.print("Yangi region nomini kiriting -> ");
        String regionName = textScanner.nextLine();

        try {
            regionService.addRegion(regionName);
        } catch (DataAlreadyException | InvalidInputException e) {
            System.err.println(e.getMessage());
        }
        System.out.println("Region muvafaqqiyatli qo'shildi");


    }

    private static void allRegions() {
        System.out.println("Barcha regionlar");

        for (int i = 0; i < regionService.getAllRegions().size(); i++) {
            System.out.println((i + 1) + ". " + regionService.getAllRegions().get(i).getName());
            System.out.println("-----Shaharlari--------");
            for (int j = 0; j < regionService.getAllRegions().get(i).getCities().size(); j++) {
                System.out.println("\t" + (j + 1) + ". " + regionService.getAllRegions().get(i).getCities().get(j).getName());
            }
        }

    }

    public static void displayRegionAndCityMenu() {
        System.out.println("-----------------------------------------");
        System.out.println("|       Region va City menusi            |");
        System.out.println("-----------------------------------------");
        System.out.println();
        System.out.println("1. Regionlarni ko'rsatish");
        System.out.println("2. Region qo'shish");
        System.out.println("3. City qo'shish");
        System.out.println("4. Region nomini o'zgartirish");
        System.out.println("5. City nomini o'zgartirish");
        System.out.println("0. Back");
        System.out.println();
    }

}