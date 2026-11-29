# Cellular Automata Simulator

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg?style=flat-square)](LICENSE)

This is a 2D cellular automation simulator library.
<img width="886" height="693" alt="img1" src="https://github.com/user-attachments/assets/36d40485-c6d1-49ac-ab26-c43bccb5612c" />

## Table of Contents

- [Requirements](#requirements)
- [Installation](#installation)
- [Example](#example)
- [A brief overview of classes](#a-brief-overview-of-classes)
- [Building from Source](#building-from-source)

## Requirements

- Java 25 or higher
- Maven 3.9.6+ or Gradle 9.1.0+

## Installation

### Maven

Add the following dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>io.github.gokfzy</groupId>
    <artifactId>cellular-automata-simulator</artifactId>
    <version>1.0.1</version>
</dependency>
```

### Gradle

```groovy
implementation 'io.github.gokfzy:cellular-automata-simulator:1.0.1'
```

## Example
For further details, see [Example](docs/EXAMPLE.md).

## A brief overview of classes
### Core
#### NeighborhoodType
The `NeighbourhoodType` enumeration contains three neighbourhood types: `NONE`, `VON_NEUMANN` and `MOORE`.

#### Data
The `Data` interface is the data storage interface for each cell, here you can define the cell’s state, such as ‘alive’ and ‘dead’ in the Game of Life.

#### Pos
The `Pos` record class represents the position of a cell in memory and consists of an X-coordinate and a Y-coordinate.

#### Cell
The `Cell` record class consists of `Data` and `Pos`, and is used to represent a cell.

#### Memory
The `Memory` class is an internal CA storage class. Simply create an instance of it.

#### Run
The `Run` class defines update rules, such as B3/S23 in the Game of Life.


### Gui
#### Demo
The `Demo` class is a demonstration programme included with the Cellular Automata Simulator library; in most cases, you simply need to create an instance and call the `start` method.

## Building from Source

Clone the repository and run the Maven build:

```bash
git clone https://github.com/gokfzy/cellular-automata-simulator.git
cd cellular-automata-simulator
mvn clean verify
```
