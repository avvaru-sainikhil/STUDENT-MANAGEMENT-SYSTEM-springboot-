let editingId = null;

window.addEventListener("DOMContentLoaded", async () => {
    try {
        const me = await apiCall("/auth/me");
        if (me.role !== "ADMIN") {
            window.location.href = "index.html";
            return;
        }
    } catch (e) {
        window.location.href = "index.html";
        return;
    }
    loadStudents();
});

async function loadStudents() {
    try {
        const students = await apiCall("/admin/students");
        renderTable(students);
    } catch (err) {
        alert("Failed to load students: " + err.message);
    }
}

function renderTable(students) {
    const tbody = document.getElementById("studentTableBody");
    tbody.innerHTML = "";
    students.forEach(s => {
        const row = document.createElement("tr");
        row.innerHTML = `
            <td>${s.rollNumber}</td>
            <td>${s.name}</td>
            <td>${s.branch}</td>
            <td>${s.semester}</td>
            <td>${s.backlogs}</td>
            <td>${s.attendancePercentage}</td>
            <td>
                <button class="btn-edit" onclick='openEditModal(${JSON.stringify(s)})'>Edit</button>
                <button class="btn-delete" onclick="deleteStudent(${s.id})">Delete</button>
            </td>
        `;
        tbody.appendChild(row);
    });
}

async function applyFilters() {
    const name = document.getElementById("filterName").value;
    const rollNumber = document.getElementById("filterRoll").value;
    const branch = document.getElementById("filterBranch").value;
    const semester = document.getElementById("filterSemester").value;

    const params = new URLSearchParams();
    if (name) params.append("name", name);
    if (rollNumber) params.append("rollNumber", rollNumber);
    if (branch) params.append("branch", branch);
    if (semester) params.append("semester", semester);

    try {
        const students = await apiCall("/admin/students/search?" + params.toString());
        renderTable(students);
    } catch (err) {
        alert("Search failed: " + err.message);
    }
}

function clearFilters() {
    document.getElementById("filterName").value = "";
    document.getElementById("filterRoll").value = "";
    document.getElementById("filterBranch").value = "";
    document.getElementById("filterSemester").value = "";
    loadStudents();
}

async function uploadPhotoIfSelected() {
    const fileInput = document.getElementById("profilePhotoFile");
    const uploadStatus = document.getElementById("uploadStatus");

    if (!fileInput.files || fileInput.files.length === 0) {
        return document.getElementById("profilePhotoUrl").value;
    }

    const file = fileInput.files[0];
    const formData = new FormData();
    formData.append("file", file);

    uploadStatus.textContent = "Uploading...";

    const response = await fetch("/api/admin/students/upload-photo", {
        method: "POST",
        credentials: "include",
        body: formData
    });

    if (!response.ok) {
        uploadStatus.textContent = "Upload failed";
        throw new Error("Photo upload failed");
    }

    const data = await response.json();
    uploadStatus.textContent = "Uploaded";
    return data.url;
}

function openAddModal() {
    editingId = null;
    document.getElementById("modalTitle").textContent = "Add Student";
    document.getElementById("studentForm").reset();
    document.getElementById("rollNumber").disabled = false;
    document.getElementById("passwordGroup").style.display = "block";
    document.getElementById("password").required = true;
    document.getElementById("formError").textContent = "";
    document.getElementById("photoPreview").style.display = "none";
    document.getElementById("uploadStatus").textContent = "";
    document.getElementById("studentModal").classList.add("active");
}

function openEditModal(student) {
    editingId = student.id;
    document.getElementById("modalTitle").textContent = "Edit Student";
    document.getElementById("studentId").value = student.id;
    document.getElementById("rollNumber").value = student.rollNumber;
    document.getElementById("rollNumber").disabled = true;
    document.getElementById("name").value = student.name;
    document.getElementById("age").value = student.age;
    document.getElementById("phoneNumber").value = student.phoneNumber;
    document.getElementById("email").value = student.email;
    document.getElementById("semester").value = student.semester;
    document.getElementById("branch").value = student.branch;
    document.getElementById("backlogs").value = student.backlogs;
    document.getElementById("attendancePercentage").value = student.attendancePercentage;
    document.getElementById("profilePhotoUrl").value = student.profilePhotoUrl || "";
    document.getElementById("photoPreview").src = student.profilePhotoUrl || "";
    document.getElementById("photoPreview").style.display = student.profilePhotoUrl ? "block" : "none";
    document.getElementById("uploadStatus").textContent = "";
    document.getElementById("passwordGroup").style.display = "none";
    document.getElementById("password").required = false;
    document.getElementById("formError").textContent = "";
    document.getElementById("studentModal").classList.add("active");
}

function closeModal() {
    document.getElementById("studentModal").classList.remove("active");
}

document.getElementById("studentForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const formError = document.getElementById("formError");
    formError.textContent = "";

    let photoUrl;
    try {
        photoUrl = await uploadPhotoIfSelected();
    } catch (err) {
        formError.textContent = "Photo upload failed, please try again";
        return;
    }

    const payload = {
        rollNumber: document.getElementById("rollNumber").value,
        name: document.getElementById("name").value,
        age: parseInt(document.getElementById("age").value),
        phoneNumber: document.getElementById("phoneNumber").value,
        email: document.getElementById("email").value,
        semester: parseInt(document.getElementById("semester").value),
        branch: document.getElementById("branch").value,
        backlogs: parseInt(document.getElementById("backlogs").value),
        attendancePercentage: parseFloat(document.getElementById("attendancePercentage").value),
        profilePhotoUrl: photoUrl,
        password: document.getElementById("password").value
    };

    try {
        if (editingId) {
            await apiCall(`/admin/students/${editingId}`, "PUT", payload);
        } else {
            await apiCall("/admin/students", "POST", payload);
        }
        closeModal();
        loadStudents();
    } catch (err) {
        formError.textContent = err.message;
    }
});

async function deleteStudent(id) {
    if (!confirm("Are you sure you want to delete this student?")) return;
    try {
        await apiCall(`/admin/students/${id}`, "DELETE");
        loadStudents();
    } catch (err) {
        alert("Delete failed: " + err.message);
    }
}

function openChangePasswordModal() {
    document.getElementById("passwordModal").classList.add("active");
}

function closePasswordModal() {
    document.getElementById("passwordModal").classList.remove("active");
    document.getElementById("changePasswordForm").reset();
    document.getElementById("passwordError").textContent = "";
}

document.getElementById("changePasswordForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const passwordError = document.getElementById("passwordError");
    passwordError.textContent = "";

    const oldPassword = document.getElementById("oldPassword").value;
    const newPassword = document.getElementById("newPassword").value;

    try {
        await apiCall("/auth/change-password", "POST", { oldPassword, newPassword });
        alert("Password updated successfully");
        closePasswordModal();
    } catch (err) {
        passwordError.textContent = err.message;
    }
});

async function logout() {
    try {
        await apiCall("/auth/logout", "POST");
    } catch (e) {}
    window.location.href = "index.html";
}