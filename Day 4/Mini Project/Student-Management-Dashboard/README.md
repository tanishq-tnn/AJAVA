# Student Management Dashboard

A small front-end student management dashboard built with HTML, CSS, JavaScript and jQuery 3.7.1, following the Day 4 jQuery mini-project specification.

## Features
- Add a student using name and email.
- Validate both fields before adding a record.
- Display success and error feedback.
- Create list items dynamically and safely with jQuery `text()`.
- Delete individual records using delegated events, `closest()`, `fadeOut()` and `remove()`.
- Hide/show the records list using `slideToggle()`.
- Update the live student count and show an empty-state message.

## Run in VS Code
1. Open this folder in Visual Studio Code.
2. Install the Live Server extension if needed.
3. Right-click `index.html` and choose **Open with Live Server**.
4. Keep an internet connection active so the jQuery CDN can load.

You can also open `index.html` directly in a browser; this project does not make AJAX or local-file requests.

## Project structure
```
Student-Management-Dashboard/
├── index.html
├── css/
│   └── style.css
├── js/
│   └── script.js
└── README.md
```

Records are held in the page only and are cleared when the page is refreshed. No backend or database is required for this assignment.
