$("#getCourses").on("click", function () {

    $.ajax({

        url: "/SM/courses/",

        method: "GET",

        dataType: "json",

        success: function (response) {

            $("#result").empty();

            response.forEach(function (course) {

                const card = $("<div>").addClass("course-card");

                $("<h2>")
                    .text(course.courseName)
                    .appendTo(card);

                $("<p>")
                    .text("Course Code: " + course.courseCode)
                    .appendTo(card);

                $("#result").append(card);

            });

        },

        error: function (error) {

            $("#result").empty();

            $("<p>")
                .addClass("error")
                .text("Failed to load courses.")
                .appendTo("#result");

            console.log(error);

        }

    });

});