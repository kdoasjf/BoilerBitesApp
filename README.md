# BoilerBites

Developing a Java and Bash command line application that helps make the decision of where to eat easier for Purdue Students, taking into dietary restrictions and food preferences by using live menu data.

## The Problem

Deciding where to eat at Purdue can be a difficult challenge, especially with dietary restrictions and favorite food/specific food preferences. Students (including me) have to browse through multiple menus/screens to view what is being served at every dining hall to decide what dining hall best suits them. 
BoilerBites is meant to simplify this process by doing the heavy lifting for the students and recommending a dining hall based on user input/preferences.

## Features
- Retrieves live menu data via the Purdue Dining API
- Compares all 5 dining halls (for Breakfast, Lunch, and Dinner)
- Searches and filters through the menus based on vegetarian preferences and user-provided keywords
- Recommends dining hall that matches the user's needs
- Provides alternative option when no preferred food options are avaliable
- Able to differentiate between open and closed dining halls
- Can save/load user preferences (if the user wishes to save their options)

## How it Works
1. The user is prompted on their dietary preference (vegetarian or not), their desired meal (Breakfast, Lunch, Dinner) and their food preference (keyword that user is looking for), or they can access previously saved preferences from a past use.
2. Then the app accesses current day menu data from Purdue's Dining API.
3. We parse through the JSON response with Jackson and turn it into usable Java data.
4. The app then runs and filters through every dining hall based on the user's inputs.
5. The designed algorithm keeps count of eligible food items that match dietary restrictions and also keeps count of food items that match the keyword put in my the user.
6. The app then recommends the dining hall that has the most preferred food items, if no preferred matches come up, then the app recommends the dining hall with the most eligible food items.
7. Users finally have the option to save their preferences for future use.

## Tech Stack

- **Language:** Bash, Java 
- **Libraries:** Maven, Jackson, Java HTTPClient
- **External tools:** Purdue Dining Hall API, Git/GitHub

## Setup

Some things are required before setup:
- JDK 21 or newer
- Git
- Bash
- Apache Maven
- Internet
Installation:
1. Clone the git repo: git clone https://github.com/kdoasjf/BoilerBitesApp.git cd BoilerBitesApp
2. Launch the app, and run the following commands
   - chmod +x run.sh
   - ./run.sh
3. Or, launch the app through Maven (run the following commands)
   - mvn compile exec:java -Dexec.mainClass=Main

## Usage

Users will launch the app (terminal application), and be prompted/interact with the app where they will enter their desired meal, dietary preference (veg or not), and a food keyword. Finally, they are asked if they want to save their preferences or not. App goes through the menus and recommends a dining hall. 

## Example Run

   
## Roadmap

Completed MVP
- [x] Retrieve Purdue Dining Hall API
- [x] Collect user input to recommend dining hall
- [x] Filter through foods/dining hall menu based on user preference
- [x] Implement recommendation algorithm

Additional Features
- [x] Save user input
- [ ] Account for proximity/distance
- [ ] Display nutritional values
- [ ] Expand allergy/dietary restrictions

## Author
Kirtan Maheswaram
https://github.com/kdoasjf
