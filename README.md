# CSEP Template Project

This repository contains the template for the CSE project. Please extend this README.md with sufficient instructions that will illustrate for your TA and the course staff how they can run your project.

To run the template project from the command line, you either need to have [Maven](https://maven.apache.org/install.html) installed on your local system (`mvn`) or you need to use the Maven wrapper (`mvnw`). 

Please make sure that you run the following to install all needed repositories for your local maven system

    mvn clean install

After which you can then execute

	mvn -pl server -am spring-boot:run

to run the server and

	mvn -pl client -am javafx:run

to run the client. Please note that the server needs to be running, before you can start the client.

Get the template project running from the command line first to ensure you have the required tools on your sytem.

Once it is working, you can try importing the project into your favorite IDE. Especially the client is a bit more tricky to set up there due to the dependency on a JavaFX SDK.
To help you get started, you can find additional instructions in the corresponding README of the client project.


# User Manual

This document contains a description/clarification
of all features added to the program.
These are as follows:

### Login

Our program contains a simple login system, in doing this, 
we made sure that all client info is client agnostic.
To log in simply sign up first with a username and password,
after which you can log in with your newly created account.

### Favoriting recipes
Favoriting a recipe is done by double-clicking a recipe in the homepage.
Removing a recipe from your favorites is as simple as double-clicking it again.

The program allows for the 

### Languages
The program is available in 4 distinct languages,
which can be switched between from the homepage.

Language support:
* English, Dutch, German, and Romanian have been implemented.
* 100% of the UI elements and system alerts are translated.
* Strings are neatly managed via resource bundles, allowing for instant language toggling.
