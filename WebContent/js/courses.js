$(function () {
    $("#courseForm").on("submit", function (event) {
        event.preventDefault();
        addCourse();
    });
});

function addCourse() {
    const course = {
        courseCode: $("#courseCode").val().trim(),
        courseName: $("#courseName").val().trim()
    };

    $.ajax({
        url: "../courses",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(course),
        success: function (response) {
            showMessage(response.message, "success");
            $("#courseForm")[0].reset();
        },
        error: function (xhr) {
            const message = xhr.responseJSON ? xhr.responseJSON.error : "Server is not available";
            showMessage(message, "error");
        }
    });
}

function showMessage(text, type) {
    $("#message").text(text).attr("class", "message " + type);
}
