$(function () {
  const $form = $("#studentForm");
  const $name = $("#name");
  const $email = $("#email");
  const $list = $("#studentList");
  const $emptyState = $("#emptyState");
  const $message = $("#message");
  const $count = $("#studentCount");
  const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  function showMessage(message, type) {
    $message.removeClass("success error").addClass(type).text(message);
  }

  function updateCount() {
    const total = $list.children("li").length;
    $count.text(total + (total === 1 ? " student" : " students"));
    $emptyState.toggle(total === 0);
  }

  $form.on("submit", function (event) {
    event.preventDefault();

    const name = $name.val().trim();
    const email = $email.val().trim();

    $message.removeClass("success error").text("");

    if (name === "") {
      showMessage("Please enter the student's name.", "error");
      $name.trigger("focus");
      return;
    }

    if (!emailPattern.test(email)) {
      showMessage("Please enter a valid email address.", "error");
      $email.trigger("focus");
      return;
    }

    // Build the record with text() so user input is treated as text, not HTML.
    const $item = $("<li>").addClass("student-item");
    const $info = $("<div>").addClass("student-info");
    $("<span>").addClass("student-name").text(name).appendTo($info);
    $("<span>").addClass("student-email").text(email).appendTo($info);

    $("<button>")
      .attr("type", "button")
      .addClass("delete")
      .text("Delete")
      .appendTo($item);

    $item.prepend($info);
    $list.append($item);
    updateCount();
    showMessage("Student added successfully!", "success");
    $form[0].reset();
    $name.trigger("focus");
  });

  // Delegated event: this also handles Delete buttons created after page load.
  $list.on("click", ".delete", function () {
    const $item = $(this).closest("li");
    $item.fadeOut(250, function () {
      $(this).remove();
      updateCount();
      showMessage("Student record deleted.", "success");
    });
  });

  $("#toggle").on("click", function () {
    $list.add($emptyState).slideToggle(250);
    const willShow = $(this).attr("aria-expanded") !== "true";
    $(this).attr("aria-expanded", String(willShow)).text(willShow ? "Hide list" : "Show list");
  });

  updateCount();
});
