function getAllStudents() {

    $.ajax({

        url: "/SM/students",
        type: "GET",
        dataType: "json",

        success: function(students) {

            $("#studentsTableBody").empty();

            if (students.length === 0) {

                $("#message").text("No students found");
                return;
            }

            $("#message").text("");

            $.each(students, function(index, student) {

                const row = $("<tr>");

                row.append($("<td>").text(student.nationalId));
                row.append($("<td>").text(student.name));
                row.append($("<td>").text(student.age));
                row.append($("<td>").text(student.grade));

                $("#studentsTableBody").append(row);

            });

        },

        error: function() {

            $("#message").text("Failed to load students");

        }

    });

}

// Load students when the page opens

$(document).ready(function() {

    getAllStudents();

});
