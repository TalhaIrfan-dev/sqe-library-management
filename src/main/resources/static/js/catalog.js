
const API_BASE = "";

const form = document.getElementById("book-form");
const catalogBody = document.getElementById("catalog-body");
const message = document.getElementById("message");

function showMessage(text, type) {
    message.textContent = text;
    message.className = type;
}

async function loadBooks() {
    try {
        const response = await fetch(`${API_BASE}/books`);

        if (!response.ok) {
            throw new Error("Unable to load books.");
        }

        const books = await response.json();
        catalogBody.innerHTML = "";

        books.forEach(book => {
            const row = document.createElement("tr");
            row.id = `row-${book.isbn}`;

            row.innerHTML = `
                <td class="book-title"></td>
                <td class="book-isbn"></td>
                <td class="book-author"></td>
                <td class="available-copies">${book.availableCopies}</td>
                <td>
                    <button
                        type="button"
                        class="borrow-btn"
                        id="borrow-btn-${book.isbn}"
                        data-isbn="${book.isbn}">
                        Borrow
                    </button>
                </td>
            `;

            row.querySelector(".book-title").textContent = book.title;
            row.querySelector(".book-isbn").textContent = book.isbn;
            row.querySelector(".book-author").textContent = book.author;

            catalogBody.appendChild(row);
        });

    } catch (error) {
        showMessage(error.message, "error");
    }
}

form.addEventListener("submit", async event => {
    event.preventDefault();

    const title = document.getElementById("title-input").value.trim();
    const isbn = document.getElementById("isbn-input").value.trim();
    const author = document.getElementById("author-input").value.trim();
    const copies = document.getElementById("copies-input").value;

    // Validate before making an API request.
    if (!title || !isbn || !author || !copies || Number(copies) < 1) {
        showMessage("Please enter all book details correctly.", "error");
        return;
    }

    try {
        const response = await fetch(`${API_BASE}/books`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                title,
                isbn,
                author,
                totalCopies: Number(copies)
            })
        });

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to add book.");
        }

        form.reset();
        showMessage("Book added successfully!", "success");
        await loadBooks();

    } catch (error) {
        showMessage(error.message, "error");
    }
});

catalogBody.addEventListener("click", async event => {
    const button = event.target.closest(".borrow-btn");

    if (!button) return;

    const isbn = button.dataset.isbn;

    button.disabled = true;

    try {
        // Use a fresh member ID for each borrow operation.
        const memberId = `WEB-${crypto.randomUUID()}`;

        const response = await fetch(
            `${API_BASE}/members/${memberId}/borrow`,
            {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({ isbn })
            }
        );

        const result = await response.json();

        if (!response.ok) {
            throw new Error(result.error || "Unable to borrow book.");
        }

        showMessage(
            `Book borrowed successfully. Available copies: ${result.availableCopies}`,
            "success"
        );

        await loadBooks();

    } catch (error) {
        showMessage(error.message, "error");
        await loadBooks();
    }
});

document.addEventListener("DOMContentLoaded", loadBooks);
