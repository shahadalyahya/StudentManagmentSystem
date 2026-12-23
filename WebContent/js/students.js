$(function () {
    $("#studentForm").on("submit", function (event) {
        event.preventDefault();
        addStudent();
    });
});

function addStudent() {
    const student = {
        nationalId: $("#nationalId").val().trim(),
        name: $("#name").val().trim(),
        age: Number($("#age").val()),
        grade: Number($("#grade").val())
    };

    $.ajax({
        url: "../students",
        type: "POST",
        contentType: "application/json",
        data: JSON.stringify(student),
        success: function (response) {
            showMessage(response.message, "success");
            $("#studentForm")[0].reset();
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
