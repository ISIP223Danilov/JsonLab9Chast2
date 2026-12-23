package com.example.jsonlab9chast2

data class Employee(
    val id: Int,
    val fullName: String,
    val salary: Int,
    val remote: Boolean,
    val department: Department,
    val skills: List<String>
)

data class Department(
    val title: String,
    val floor: Int
)

data class EmployeeResponse(
    val employees: List<Employee> = emptyList(),
    val total: Int = 0
)