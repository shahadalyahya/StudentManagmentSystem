const studentsTableBody = document.getElementById("studentsTableBody");
const message = document.getElementById("message");

// Get all students using AJAX
function getAllStudents() {

    const xhr = new XMLHttpRequest();

xhr.open("GET", "../students", true);
    xhr.onload = function() {

        if (xhr.status === 200) {

            const students = JSON.parse(xhr.responseText);

            studentsTableBody.innerHTML = "";

            if (students.length === 0) {
                message.textContent = "No students found";
                return;
            }

            message.textContent = "";

            students.forEach(function(student) {

                const row = document.createElement("tr");

                const nationalIdCell = document.createElement("td");
                nationalIdCell.textContent = student.nationalId;

                const nameCell = document.createElement("td");
                nameCell.textContent = student.name;

                const ageCell = document.createElement("td");
                ageCell.textContent = student.age;

                const gradeCell = document.createElement("td");
                gradeCell.textContent = student.grade;

                row.appendChild(nationalIdCell);
                row.appendChild(nameCell);
                row.appendChild(ageCell);
                row.appendChild(gradeCell);

                studentsTableBody.appendChild(row);

            });

        } else {
            message.textContent = "Failed to load students";
        }
    };

    xhr.onerror = function() {
        message.textContent = "Connection error";
    };

    xhr.send();
}

// Load students when the page opens
getAllStudents();