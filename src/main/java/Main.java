import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.util.Scanner;
import java.io.File;
import java.io.PrintWriter;
import java.time.Duration;

public class Main {

    public static void savePreferences(boolean vegetarian, String meal, String preference) {
        try (PrintWriter pw = new PrintWriter("preferences.txt")) {
            pw.println(vegetarian);
            pw.println(meal);
            pw.println(preference);
            System.out.println("User data successfully saved!");
        } catch (IOException e) {
            System.out.println("Unable to save user data.");
        }
    }

    public static String[] loadPreferences() {
        try (Scanner reader = new Scanner(new File("preferences.txt"))) {
            if(!reader.hasNextLine()) {
                System.out.println("Incomplete preference file");
                return null;
            }
            String veg = reader.nextLine().trim().toLowerCase();

            if(!reader.hasNextLine()) {
                System.out.println("Incomplete preference file");
                return null;
            }
            String meal = reader.nextLine().trim().toLowerCase();

            String preference = "";
            if(reader.hasNextLine()) {
                preference = reader.nextLine().trim().toLowerCase();
            }
            if(!veg.equals("true") && !veg.equals("false")) {
                System.out.println("Entered option is not a valid option.");
                return null;
            }
            if(!meal.equals("breakfast") && !meal.equals("lunch") && !meal.equals("dinner")) {
                System.out.println("Entered option is not a valid option.");
                return null;
            }



            return new String[]{veg, meal, preference};
        } catch (IOException e) {
            System.out.println("Unable to load saved preferences.");
            return null;
        }
    }

    public static JsonNode fetchMenu(String location, String date) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.hfs.purdue.edu/menus/v2/locations/" + location + "/" + date))
                .GET()
                .timeout(Duration.ofSeconds(10))
                .build();
        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() != 200){
            throw new IOException("Status code error: " + response.statusCode());
        }
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(response.body());
        return root;
    }

    public static int[] analyzeMenu(JsonNode root, boolean vegOnly, String selectedMeal, String preference) throws IOException{
        JsonNode meals = root.path("Meals");
        if(!meals.isArray()) {
            throw new IOException("Invalid Menu Date.");
        }
        int matchingCount = 0;
        int eligibleCount = 0;
        for(JsonNode mealType : meals) {
            String mealName = mealType.path("Name").asText();
            String status = mealType.path("Status").asText();
            if (!mealName.equalsIgnoreCase(selectedMeal)) {
                continue;
            }
            if (status.equalsIgnoreCase("Closed")) {
                return new int[]{-1, -1};
            }
            JsonNode station = mealType.path("Stations");
            for(JsonNode stationType : station) {
                JsonNode foods = stationType.path("Items");
                for(JsonNode food : foods) {
                    String foodName = food.path("Name").asText();
                    if(foodName.isBlank()){
                        continue;
                    }
                    boolean isVeg = food.path("IsVegetarian").asBoolean();
                    boolean nutrition = food.path("NutritionReady").asBoolean();
                    if(!vegOnly || (isVeg && nutrition)) {
                        if(foodName.toLowerCase().contains(preference) || preference.isEmpty()) {
                            matchingCount++;   
                        }
                        eligibleCount++;
                    }
                }
            }
           
        }
        return new int[]{matchingCount, eligibleCount};
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        LocalDate today = LocalDate.now();
        String formattedDate = today.toString();

        boolean vegPreference = false;
        String mealChoice = "";
        String preference = "";
        boolean reusePreferences = false;
        
        System.out.println("========================================");
        System.out.println("              BOILERBITES");
        System.out.println("       Purdue Dining Recommendation");
        System.out.println("========================================");
        System.out.println();
        System.out.println("Date: " + formattedDate);
        System.out.println();

        File savedFile = new File("preferences.txt");
        if(savedFile.exists()) {
                String[] temp = loadPreferences();
                if(temp != null) {
                    System.out.println("Saved preferences found: \n");
                    System.out.println("Vegetarian Only: " + temp[0]);
                    System.out.println("Selected Meal: " + temp[1]);
                    System.out.println("Food Preference: " + temp[2]);
                    System.out.println();
                    
                    String yesOrNo;
                    do {
                        System.out.print("Would you like to reuse your saved preferences?\n(yes/no): ");
                        yesOrNo = input.nextLine();
                        yesOrNo = yesOrNo.trim().toLowerCase();

                        if(!yesOrNo.equals("yes") && !yesOrNo.equals("no")) {
                            System.out.println("Invalid option. Try again");
                        }

                    } while (!yesOrNo.equals("yes") && !yesOrNo.equals("no"));
                    if(yesOrNo.equals("yes")) {
                        reusePreferences = true;
                        vegPreference = Boolean.parseBoolean(temp[0]);
                        mealChoice = temp[1];
                        preference = temp[2];  
                    }
                }
        }

       

        String vegOption;
        if(!reusePreferences){
            do {
                System.out.print("Are you vegetarian? (yes/no): ");
                vegOption = input.nextLine();
                vegOption = vegOption.trim().toLowerCase();

                if(!vegOption.equals("yes") && !vegOption.equals("no")) {
                    System.out.println("Invalid option. Try again");
                }

            } while (!vegOption.equals("yes") && !vegOption.equals("no"));

            if (vegOption.equals("yes")) {
                vegPreference = true;
            }
        }


        if (!reusePreferences) {
            do {
                System.out.print("Which meal are you looking for?\n1. Breakfast\n2. Lunch\n3. Dinner\nEnter your choice: ");
                mealChoice = input.nextLine();
                mealChoice = mealChoice.trim();

                if(!mealChoice.equals("1") && !mealChoice.equals("2") && !mealChoice.equals("3")) {
                    System.out.println("Invalid option. Try again");
                }

            } while (!mealChoice.equals("1") && !mealChoice.equals("2") && !mealChoice.equals("3"));

            if(mealChoice.equals("1")) {
                mealChoice = "Breakfast";
            } else if (mealChoice.equals("2")) {
                mealChoice = "Lunch";
            } else {
                mealChoice = "Dinner";
            }
        
            System.out.print("What food are you craving?\n(Press enter if you have no preference): ");
            preference = input.nextLine();
            preference = preference.trim().toLowerCase();
            System.out.print("Save preferences for future sessions? (yes/no): ");
            String shouldSave = input.nextLine();
            shouldSave = shouldSave.trim().toLowerCase();
            if(shouldSave.equals("yes")) {
                savePreferences(vegPreference, mealChoice, preference);
            }
        }

        
        String[] diningHallLocs = {"Wiley", "Ford", "Earhart", "Windsor", "Hillenbrand"};

        System.out.println();
        System.out.println("------------ YOUR PREFERENCES ----------");
        System.out.printf("%-18s %s%n", "Vegetarian Only:", vegPreference);
        System.out.printf("%-18s %s%n", "Selected Meal:", mealChoice);
        System.out.printf("%-18s %s%n", "Food Preference:", preference);
        System.out.println("----------------------------------------");
        System.out.println();
        System.out.println("Analyzing dining halls...");


        String bestHall = "";
        String altHall = "";
        int altEligibleCount = 0;
        int bestMatchCount = 0;
        int menusAccessed = 0;
        int bestEligibleCount = 0;
        int closedHalls = 0;

        for(int i = 0; i < diningHallLocs.length; i++) {
            try{
                JsonNode temp = fetchMenu(diningHallLocs[i], formattedDate);
                int[] menuCount = analyzeMenu(temp, vegPreference, mealChoice, preference);
                menusAccessed++;
                if(menuCount[0] == -1){
                    closedHalls++;
                    System.out.println(diningHallLocs[i] + " is closed for the selected meal.");
                    continue;
                }
                if(menuCount[0] > bestMatchCount) {
                    bestMatchCount = menuCount[0];
                    bestHall = diningHallLocs[i];
                    bestEligibleCount = menuCount[1];
                }
                if(menuCount[1] > altEligibleCount) {
                    altHall = diningHallLocs[i];
                    altEligibleCount = menuCount[1];
                }
                System.out.printf("%-12s %3d eligible | %3d preferred%n", diningHallLocs[i], menuCount[1], menuCount[0]);
            } catch (IOException e) {
                System.out.println(diningHallLocs[i] + ": Unable to retrieve menu. " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Menu retrieval interrupted.");
                return;
            }
            
        }
        if(menusAccessed == 0) {
            System.out.println("Unable to retrieve menu data.");
        } else if (closedHalls == diningHallLocs.length) {
            System.out.println("All dining halls are closed for selected meal.");
        } else if (altEligibleCount == 0) {
            System.out.println("No dining halls with matching/eligible food items were found.");
        } else if (bestMatchCount == 0) {
            System.out.println();
            System.out.println("========================================");
            System.out.println("          NO PREFERRED MATCHES");
            System.out.println("========================================");
            System.out.println();

            System.out.printf("No food items matching \"%s\" were found%n", preference);
            System.out.println("for your selected meal and dietary preference.");
            System.out.println();

            System.out.println("However, other eligible food options are available.");
            System.out.println();

            System.out.printf("Alternative Dining Hall: %s%n", altHall);
            System.out.printf("Total Eligible Options: %d%n", altEligibleCount);
            System.out.println();

            System.out.println("Reason:");
            System.out.printf("%s offers the most eligible food options%n", altHall);
            System.out.println("for your selected meal and dietary preference.");
            System.out.println();

            System.out.println("Try another keyword or explore these alternatives.");
        } else {
            System.out.println();
            System.out.println("========================================");
            System.out.println("          YOUR RECOMMENDATION");
            System.out.println("========================================");
            System.out.println();

            System.out.printf("Recommended Dining Hall: %s%n", bestHall);
            System.out.println();
            System.out.println("Reason: ");
            if(preference.equals("")) {
                System.out.printf("%s has the most eligible food options%n", bestHall);
                System.out.println("for your selected meal and dietary preference (since no preference was set).");
            } else {
                System.out.printf("%s has the most matching \"%s\" options%n", bestHall, preference);
                System.out.println("for your selected meal and dietary preference.");
            }
            System.out.println();
            System.out.printf("Preferred Food Matches: %d%n", bestMatchCount);
            System.out.printf("Total Eligible Options: %d%n", bestEligibleCount);
            System.out.println();
            System.out.println("Enjoy your meal!");
        }
        
        System.out.println("========================================");
        input.close();
    }
}