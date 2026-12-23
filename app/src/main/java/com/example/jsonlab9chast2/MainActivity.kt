package com.example.jsonlab9chast2

import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatCheckBox
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private val parser = JsonParser()

    private lateinit var adapter: EmployeeAdapter
    private lateinit var tvInfo: TextView
    private lateinit var tvResultJson: TextView
    private lateinit var etMinSalary: EditText

    private var allEmployees: List<Employee> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etMinSalary = findViewById(R.id.etMinSalary)
        val btnFilter = findViewById<Button>(R.id.btnFilter)
        val btnSort = findViewById<Button>(R.id.btnSort)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        tvInfo = findViewById(R.id.tvInfo)
        tvResultJson = findViewById(R.id.tvResultJson)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        // 1. Читаем JSON из res/raw/data.json
        val jsonText = resources.openRawResource(R.raw.data)
            .bufferedReader()
            .use { it.readText() }

        // 2. Разбираем через Gson (в отдельном классе JsonParser)
        parser.parse(jsonText)
            .onSuccess { response ->
                allEmployees = response.employees
                adapter = EmployeeAdapter(allEmployees)
                recyclerView.layoutManager = LinearLayoutManager(this)
                recyclerView.adapter = adapter

                showSum(allEmployees)
                tvResultJson.text = "Данные загружены: ${allEmployees.size} записей"
            }
            .onFailure { e ->
                tvInfo.text = "Ошибка разбора JSON: ${e.message}"
                Toast.makeText(this, "Некорректный JSON", Toast.LENGTH_LONG).show()
                adapter = EmployeeAdapter(emptyList())
                recyclerView.layoutManager = LinearLayoutManager(this)
                recyclerView.adapter = adapter
                tvResultJson.text = ""
            }

        // 4. Фильтр: salary строго больше введённого числа
        btnFilter.setOnClickListener {
            val text = etMinSalary.text.toString().trim()
            if (text.isEmpty()) {
                etMinSalary.error = "Введите число"
                return@setOnClickListener
            }
            val min = text.toIntOrNull()
            if (min == null) {
                etMinSalary.error = "Должно быть число"
                return@setOnClickListener
            }
            val filtered = allEmployees.filter { it.salary > min }
            adapter.submit(filtered)
            showSum(filtered, prefix = "Фильтр: salary > $min | ")
            tvResultJson.text = "Фильтр применён: salary > $min, найдено ${filtered.size}"
        }

        // 5. Сортировка по salary по убыванию
        btnSort.setOnClickListener {
            val sorted = allEmployees.sortedByDescending { it.salary }
            allEmployees = sorted
            adapter.submit(sorted)
            showSum(sorted)
            tvInfo.text = "Отсортировано по salary (по убыванию) | " + tvInfo.text
            tvResultJson.text = "Список отсортирован по salary (убывание)"
        }

        // 7. Добавить нового сотрудника
        btnAdd.setOnClickListener { showAddDialog() }
    }

    /** Сумма salary + группировка по remote — в tvInfo. */
    private fun showSum(list: List<Employee>, prefix: String = "") {
        val sum = list.sumOf { it.salary }
        val grouped = list.groupingBy { it.remote }.eachCount()
        val remoteCount = grouped[true] ?: 0
        val officeCount = grouped[false] ?: 0
        tvInfo.text = "${prefix}Сумма salary: $sum ₽ | Удалённо: $remoteCount | В офисе: $officeCount"
    }

    /** Диалог добавления нового сотрудника. */
    private fun showAddDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 32)
        }
        val etId = EditText(this).apply {
            hint = "id (пусто = авто)"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val etName = EditText(this).apply { hint = "fullName" }
        val etSalary = EditText(this).apply {
            hint = "salary"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val etDept = EditText(this).apply { hint = "department.title" }
        val etFloor = EditText(this).apply {
            hint = "department.floor"
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val etSkills = EditText(this).apply { hint = "skills через запятую" }
        val cbRemote = AppCompatCheckBox(this).apply { text = "remote" }

        container.addView(etId)
        container.addView(etName)
        container.addView(etSalary)
        container.addView(etDept)
        container.addView(etFloor)
        container.addView(etSkills)
        container.addView(cbRemote)

        AlertDialog.Builder(this)
            .setTitle("Новый сотрудник")
            .setView(container)
            .setPositiveButton("Добавить") { _, _ ->
                val name = etName.text.toString().trim()
                if (name.isEmpty()) {
                    Toast.makeText(this, "Введите имя", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val id = etId.text.toString().trim().toIntOrNull()
                    ?: ((allEmployees.maxOfOrNull { it.id } ?: 0) + 1)
                val salary = etSalary.text.toString().trim().toIntOrNull() ?: 0
                val dept = etDept.text.toString().trim().ifEmpty { "Без отдела" }
                val floor = etFloor.text.toString().trim().toIntOrNull() ?: 0
                val skills = etSkills.text.toString()
                    .split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val remote = cbRemote.isChecked

                val newEmp = Employee(
                    id = id,
                    fullName = name,
                    salary = salary,
                    remote = remote,
                    department = Department(dept, floor),
                    skills = skills
                )
                allEmployees = allEmployees + newEmp
                adapter.submit(allEmployees)
                showSum(allEmployees)

                // Вывод обратно в JSON с отступами — TextView и Logcat
                val response = EmployeeResponse(allEmployees, allEmployees.size)
                val pretty = parser.toPrettyJson(response)
                tvResultJson.text = pretty
                Log.d("JSON_LAB", pretty)

                Toast.makeText(this, "Сотрудник добавлен", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}