package com.example.studenttaskmanager.data

// Categories shown as filter chips. "Project" has no sample tasks on purpose,
// so you can see the empty state by selecting it.
val categories = listOf("Homework", "Exam", "Reading", "Project", "Personal")

val sampleTasks = listOf(
    Task(1, "Complete Android Assignment", "Build the Student Task Manager screens with Jetpack Compose.", "Homework", false),
    Task(2, "Prepare for Database Exam", "Review SQL joins, normalization and ER diagrams.", "Exam", false),
    Task(3, "Read Software Engineering Chapter", "Read about agile methods and write short notes.", "Reading", false),
    Task(4, "Submit Research Report", "Upload the final PDF to the university portal.", "Homework", true),
    Task(5, "Practice English Speaking", "Rehearse a five-minute presentation with a friend.", "Personal", false),
    Task(6, "Revise Statistics Quiz Topics", "Go through probability and hypothesis testing examples.", "Exam", false),
    Task(7, "Write the essay about the impact of information systems on modern business and society", "Two pages, include at least three sources.", "Homework", false),
    Task(8, "Read Operating Systems Chapter 3", "Focus on processes, threads and scheduling.", "Reading", true),
    Task(9, "Finish Linear Algebra Worksheet", "Problems 1 to 10 about matrices and determinants.", "Homework", false),
    Task(10, "Review Computer Networks for Midterm", "Revise the OSI model, TCP and IP addressing.", "Exam", false),
    Task(11, "Read Research Papers for Thesis", "Pick three papers and summarize the main ideas.", "Reading", false),
    Task(12, "Plan Weekly Study Schedule", "Write a timetable for the next week.", "Personal", true)
)