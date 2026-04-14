
        window.onload = () => getAllBooks();

        function showToast(message, type = 'success') {
            const container = document.getElementById('toast-container');
            const toast = document.createElement('div');
            toast.className = `toast toast-${type}`;
            toast.innerText = message;
            container.appendChild(toast);
            setTimeout(() => { if(toast.parentElement) toast.parentElement.removeChild(toast); }, 3100);
        }

        async function errorCheck(res) {
            if(!res.ok) {
                const text = await res.text();
                try {
                    const parsed = JSON.parse(text);
                    if(parsed && typeof parsed === 'object') {
                        let errors = [];
                        for(let key in parsed) errors.push(parsed[key]);
                        throw new Error(errors.join(" | "));
                    }
                } catch(e) { }
                throw new Error("Action failed. Server responded with an error.");
            }
            return res.json().catch(() => ({})); 
        }

        function addBook() {
            const title = document.getElementById("title").value.trim();
            const author = document.getElementById("author").value.trim();
            const status = document.getElementById("status").value;

            if(!title || !author) {
                showToast("Title and Author are required fields!", "error");
                return;
            }

            fetch("http://localhost:8080/books/add", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ title, author, status })
            })
            .then(errorCheck)
            .then(data => {
                showToast(`Success: "Book Added with ID: #${data.bookId}"`, "success");
                document.getElementById("title").value = "";
                document.getElementById("author").value = "";
                getAllBooks();
            })
            .catch(err => {
                showToast(err.message, "error");
            });
        }

        function renderTable(data) {
            const table = document.getElementById("table");
            let html = `<thead><tr><th>ID</th><th>Title</th><th>Author</th><th>Status</th><th>Actions</th></tr></thead><tbody>`;
            if(data.length === 0) {
                html += `<tr><td colspan="5" style="text-align:center; padding: 40px; color: var(--muted)">No books found.</td></tr>`;
            } else {
                data.forEach(book => {
                    const isIssued = book.status === 'Issued';
                    const badgeCls = isIssued ? 'badge-issued' : 'badge-available';
                    
                    html += `<tr>
                                <td><strong>#${book.bookId}</strong></td>
                                <td style="font-weight:600">${book.title}</td>
                                <td>${book.author}</td>
                                <td><span class="badge ${badgeCls}">${book.status}</span></td>
                                <td>
                                    <div class="action-btns">
                                        <button class="btn-pill btn-issue" onclick="issue(${book.bookId})">Issue</button>
                                        <button class="btn-pill btn-return" onclick="returnBook(${book.bookId})">Return</button>
                                        <button class="btn-pill btn-edit" onclick="openEditModal(${book.bookId}, '${book.title.replace(/'/g, "\\'")}', '${book.author.replace(/'/g, "\\'")}', '${book.status}')">Edit</button>
                                        <button class="btn-pill btn-delete" onclick="openDeleteModal(${book.bookId}, '${book.title.replace(/'/g, "\\'")}')">Delete</button>
                                    </div>
                                </td>
                             </tr>`;
                });
            }
            html += `</tbody>`;
            table.innerHTML = html;
        }

        function getAllBooks() {
            document.getElementById("table").innerHTML = `<tr><td colspan="5"><div class="loader-container"><div class="spinner"></div></div></td></tr>`;
            fetch("http://localhost:8080/books/all")
            .then(res => res.json())
            .then(renderTable)
            .catch(err => showToast("Network Error: Failed to fetch books", "error"));
        }

        function searchBooks() {
            const query = document.getElementById("searchInput").value.trim();
            if(!query) return getAllBooks();
            
            document.getElementById("table").innerHTML = `<tr><td colspan="5"><div class="loader-container"><div class="spinner"></div></div></td></tr>`;
            fetch("http://localhost:8080/books/search?query=" + encodeURIComponent(query))
            .then(res => res.json())
            .then(renderTable)
            .catch(err => showToast("Network Error: Failed to search books", "error"));
        }

        function issue(id) {
            fetch("http://localhost:8080/books/issue/" + id, { method: "PUT" })
            .then(() => { showToast(\`Book #\${id} Issued!\`, "success"); getAllBooks(); })
            .catch(() => showToast("Error executing issue command", "error"));
        }

        function returnBook(id) {
            fetch("http://localhost:8080/books/return/" + id, { method: "PUT" })
            .then(() => { showToast(\`Book #\${id} Returned!\`, "success"); getAllBooks(); })
            .catch(() => showToast("Error executing return command", "error"));
        }

        // Edit
        function openEditModal(id, title, author, status) {
            document.getElementById("editId").value = id;
            document.getElementById("editTitle").value = title;
            document.getElementById("editAuthor").value = author;
            document.getElementById("editStatus").value = status;
            document.getElementById("editModal").classList.add("show");
        }

        function closeEditModal() { document.getElementById("editModal").classList.remove("show"); }

        function saveEdit() {
            const id = document.getElementById("editId").value;
            const title = document.getElementById("editTitle").value.trim();
            const author = document.getElementById("editAuthor").value.trim();
            const status = document.getElementById("editStatus").value;

            if(!title || !author) return showToast("Title and Author cannot be empty", "error");

            fetch("http://localhost:8080/books/update/" + id, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({ title, author, status })
            })
            .then(errorCheck)
            .then(() => {
                showToast(\`Book #\${id} Updated!\`, "success");
                closeEditModal();
                getAllBooks();
            })
            .catch(err => showToast(err.message, "error"));
        }

        // Delete
        function openDeleteModal(id, title) {
            document.getElementById("deleteId").value = id;
            document.getElementById("deleteBookInfo").innerText = title + " (ID: " + id + ")";
            document.getElementById("deleteModal").classList.add("show");
        }

        function closeDeleteModal() { document.getElementById("deleteModal").classList.remove("show"); }

        function executeDelete() {
            const id = document.getElementById("deleteId").value;
            fetch("http://localhost:8080/books/delete/" + id, { method: "DELETE" })
            .then(() => {
                showToast(\`Book #\${id} Deleted!\`, "success");
                closeDeleteModal();
                getAllBooks();
            }).catch(() => showToast("Error deleting book", "error"));
        }
    
