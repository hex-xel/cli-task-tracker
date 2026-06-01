# CLI Task Tracker

A simple command-line task management application built in Java that allows users to create, update, and track tasks with different statuses.

## Project URL

https://github.com/hex-xel/cli-task-tracker

## Overview

The CLI Task Tracker is a lightweight task management system that stores tasks in JSON format. It supports essential task operations including creating new tasks, updating descriptions and statuses, deleting tasks, and viewing tasks filtered by status.

## Features

- Add new tasks with auto-incrementing IDs
- Update task descriptions and statuses
- Delete tasks
- Mark tasks as In Progress or Done
- List all tasks or filter by status (To Do, In Progress, Done)
- Persistent storage using JSON format
- Timestamps for task creation and updates

## Project Structure

- `Main.java` - Entry point for the CLI application with command parsing
- `Task.java` - Task model class with properties like ID, description, status, and timestamps
- `TaskManager.java` - Core business logic for managing tasks (add, update, delete, list)
- `tasks.json` - JSON file for persistent task storage

## Usage

Compile the project:
```
javac *.java
```

Run commands:
```
java Main add "Task description"
java Main update [id] "New description"
java Main delete [id]
java Main markInProgress [id]
java Main markDone [id]
java Main list
java Main list [status]
```

## Task Statuses

- To Do (default)
- In Progress
- Done
