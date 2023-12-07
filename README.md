# Food delivery - Spring Application

## Introduction

The goal of this exercise is to add Spring Core to the Food Delivery application.

The following Spring features will be used:

- Beans definition with annotation-based configuration.
- Bean creation and dependency injection.
- Configuration injection.

## Overview

Spring application will be started by a new class: `SpringApplicationStarter` - already created.

- It is responsible to create the Spring Application context
- Get the main bean (Application) that contains the application logic and pass execution to that.

`SpringApplicationStarter` relies on a Spring configuration class named `SpringConfig`, which is also available in the project.

The application configuration is stored in a file named `application.properties`, which is also provided in the template project.
It contains only a single configuration value, the baseDirPath

## Required changes

### Build

Take you food delivery build solution and copy the source into the template repository `application`, `service` and `persistence` submodules.

Add the following spring dependencies to each module:

- groupId: `org.springframework`
- version: `5.3.23`
- artifacts: `spring-core` and `spring-context`

### Application

`Application` should not create data store, service, or view. These dependencies will be created by Spring and injected via constructor.

Create the following constructor: `public Application(FoodDeliveryService service, DataStore dataStore, View view)` 

Make sure that `Application` has a public run() method that runs the application logic. The first call should be: `dataStore.init()`

Remove main method.

### Data Store

`DataStore` interface

- add init() method to it.

`FileDataStore`

- It should define the following constructor: `public FileDataStore(@Value("${baseDirPath}") String baseDirPath)`

### Spring Beans

Add @Componenet annotation to the following classes

- Application
- FileDataStore
- DefaultFoodDeliveryService
- Your View implementation
