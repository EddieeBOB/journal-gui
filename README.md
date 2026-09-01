# RateMyEverything (CPSC 210 Project)
## rate custom items in custom categories

My project is to create an application that lets the user rate anything they want. It lets you enter **custom catergories** and **custom items** in the categories to _rate_. Every item in the categories will get a _star_ rating of 1 to 5, a limited description, the title and possibly an cover image. Possible features inculding having multiple ratings, sorting items by ratings, having catergories within catergories and showing images. Since this project is very customizble, people can use this to store anything they want. This project interest me because it allows me to keep events that I've done into some sort of lists. Shows, games, or music can be revisited by ratings and also keeps a little memory of how I felt about the item. 

## User Stories
 - As a user, I want to make items
 - As a user, I want to able to add items that I want to rate into categories
 - As a user, I want to make categories
 - As a user, I want to choose a rating from 1 to 5 for the item
 - As a user, I want to be able to save my categories to files
 - As a user, I want to be able to load my categories from files

    ### Future User Stories
 - As a user, I want to sort the items in the categories by rating

#  Instructions for End User
- Run the app with `./gradlew run` (the Gradle wrapper downloads JDK 21 and JavaFX on first use)
- You can view the categories you have added in the sidebar on the left
- You can add a category by clicking "+ New category", which opens a form in place
- You can select a category to see its description, average rating and items
- You can add an item by clicking "+ Add item" and setting its stars in the form
- You can rate an item by clicking a star on its card; clicking the current rating again clears it
- You can remove an item from the "..." menu on its card
- You can remove a category or clear its items from the "..." menu beside the category title
- You can save the state by clicking "Save" and load it by clicking "Load"
- You can view the event log by clicking "Event log"

## Development
- `./gradlew run` launches the app
- `./gradlew test` runs the test suite
- `./gradlew checkstyleMain` reports style violations (reported, not enforced)

## Phase 4: Task 2 (Sample Log)
- Item is added to category abc: (item name)
- Item removed from category abc: (item name)
- All items cleared from category: (name)
- Rating increased for item (item name) to (num)
- Rating decreased for item (item name) to (num)
- Rating reset for item (item name)
- Category (category name) is added to RatingList
- Category (category name) is removed from RatingList

# Phase 4: Task 3
![uml](UML.png)

First, I would enforce rating (0-5) into its bounds using try/catch and adding exceptions. Furthermore, I would also add condition to ensure no duplicates are allowed in categories and items. These can make the entire model more robust, avoids any errors later. I would also like to add a RatingAppHandler where it has operations that UI calls. This is to make sure that UI can stay simple, only creating panels and other UI components while isolating UI from model manipulation.
