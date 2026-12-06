package com.example.studenttaskmanager.data.remote

// Classes that match the JSON from https://dummyjson.com/todos
// The names must be the same as the JSON keys, so Gson can fill them.
//
// {
//   "todos": [ { "id": 1, "todo": "Do something nice...", "completed": false, "userId": 152 } ],
//   "total": 254, "skip": 0, "limit": 20
// }

// The list is wrapped in an object, so we need this wrapper class
data class TodosResponse(
    val todos: List<TodoDto>
)

// One todo exactly as the API sends it (DTO = "data transfer object")
data class TodoDto(
    val id: Int,
    val todo: String,
    val completed: Boolean,
    val userId: Int
)
