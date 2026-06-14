const role = localStorage.getItem("role");
const fullName = localStorage.getItem("fullName");
const token = localStorage.getItem("token");

if (!token) {
  window.location.href = "/";
}

document.getElementById("welcome-name").textContent = fullName || "Student";
document.getElementById("role-badge").textContent = role || "STUDENT";
document.getElementById("role-description").textContent =
  role === "ADMIN"
    ? "You are reviewing all student registrations and updating their status."
    : "Complete your registration workflow and track your own submissions.";

const viewButtons = document.querySelectorAll(".nav-item");
const viewPanels = document.querySelectorAll(".view-panel");
const applicationsBody = document.getElementById("applications-body");
const adminOverviewCard = document.getElementById("admin-overview-card");
const workflowTitle = document.getElementById("workflow-title");
const workflowCopy = document.getElementById("workflow-copy");
const wizardCopy = document.getElementById("wizard-copy");
const launchWizardButton = document.getElementById("launch-wizard");
const reviewApplicationsButton = document.getElementById("review-applications");
const wizardNavButton = document.querySelector('[data-view="wizard"]');

viewButtons.forEach((button) => {
  button.addEventListener("click", () => openView(button.dataset.view));
});

launchWizardButton.addEventListener("click", () => openView("wizard"));
reviewApplicationsButton?.addEventListener("click", () => openView("applications"));
document.getElementById("refresh-applications").addEventListener("click", loadApplications);
document.getElementById("logout-button").addEventListener("click", () => {
  localStorage.clear();
  window.location.href = "/";
});

if (role === "ADMIN") {
  adminOverviewCard.classList.remove("hidden");
  workflowTitle.textContent = "Admin Review Summary";
  workflowCopy.textContent = "Admins review submissions in the applications section instead of filling the wizard.";
  wizardCopy.textContent = "Admin users do not submit new applications. Use the applications screen to manage statuses.";
  launchWizardButton.textContent = "Open Applications";
  launchWizardButton.addEventListener("click", () => openView("applications"));
  wizardNavButton.textContent = "Admin Notes";
} else {
  adminOverviewCard.classList.add("hidden");
}

function openView(viewId) {
  if (role === "ADMIN" && viewId === "wizard") {
    const message = document.getElementById("wizard-message");
    setWizardMessage("Admin users review applications instead of submitting new ones.", "status-error");
    viewId = "applications";
  }

  viewButtons.forEach((item) => item.classList.remove("active"));
  viewPanels.forEach((panel) => panel.classList.remove("active"));
  document.querySelector(`[data-view="${viewId}"]`)?.classList.add("active");
  document.getElementById(viewId)?.classList.add("active");
}

let currentStep = 1;
const steps = document.querySelectorAll(".wizard-step");
const wizardBar = document.getElementById("wizard-bar");
const stepNumber = document.getElementById("step-number");
const nextButton = document.getElementById("next-step");
const prevButton = document.getElementById("prev-step");
const submitButton = document.getElementById("submit-application");
const wizardForm = document.getElementById("wizard-form");
const wizardMessage = document.getElementById("wizard-message");

function renderStep() {
  steps.forEach((step) => step.classList.remove("active"));
  document.querySelector(`.wizard-step[data-step="${currentStep}"]`).classList.add("active");
  stepNumber.textContent = String(currentStep);
  wizardBar.style.width = `${currentStep * 25}%`;
  prevButton.style.visibility = currentStep === 1 ? "hidden" : "visible";
  nextButton.classList.toggle("hidden", currentStep === 4);
  submitButton.classList.toggle("hidden", currentStep !== 4);
}

function getStepElement(stepNumberValue) {
  return document.querySelector(`.wizard-step[data-step="${stepNumberValue}"]`);
}

function validateStep(stepNumberValue) {
  const step = getStepElement(stepNumberValue);
  const fields = step.querySelectorAll("input, select, textarea");

  for (const field of fields) {
    if (!field.checkValidity()) {
      field.reportValidity();
      return false;
    }
  }

  return true;
}

function setWizardMessage(text, type = "") {
  wizardMessage.textContent = text;
  wizardMessage.className = type ? `status-text ${type}` : "status-text";
}

nextButton.addEventListener("click", () => {
  if (!validateStep(currentStep)) {
    setWizardMessage("Please complete the required fields in this step.", "status-error");
    return;
  }

  if (currentStep < 4) {
    currentStep += 1;
    setWizardMessage("");
    renderStep();
  }
});

prevButton.addEventListener("click", () => {
  if (currentStep > 1) {
    currentStep -= 1;
    setWizardMessage("");
    renderStep();
  }
});

wizardForm.addEventListener("submit", async (event) => {
  event.preventDefault();
  const submitAction = document.getElementById("submit-application");
  if (role === "ADMIN") {
    setWizardMessage("Admin users cannot submit student applications.", "status-error");
    return;
  }

  for (let step = 1; step <= 4; step += 1) {
    if (!validateStep(step)) {
      currentStep = step;
      renderStep();
      setWizardMessage("Please complete all required fields before submitting.", "status-error");
      return;
    }
  }

  setWizardMessage("Submitting application...");
  submitAction.disabled = true;

  const payload = {
    phone: document.getElementById("phone").value.trim(),
    dateOfBirth: document.getElementById("dateOfBirth").value,
    gender: document.getElementById("gender").value,
    addressLine: document.getElementById("addressLine").value.trim(),
    city: document.getElementById("city").value.trim(),
    state: document.getElementById("state").value.trim(),
    postalCode: document.getElementById("postalCode").value.trim(),
    guardianName: document.getElementById("guardianName").value.trim(),
    courseName: document.getElementById("courseName").value.trim(),
    departmentName: document.getElementById("departmentName").value.trim(),
    semester: Number(document.getElementById("semester").value),
    enrollmentYear: Number(document.getElementById("enrollmentYear").value),
    previousQualification: document.getElementById("previousQualification").value.trim(),
    statementOfPurpose: document.getElementById("statementOfPurpose").value.trim()
  };

  try {
    await apiRequest("/applications", {
      method: "POST",
      body: JSON.stringify(payload)
    });

    setWizardMessage("Application submitted successfully. Check the Applications tab to review it.", "status-success");
    wizardForm.reset();
    currentStep = 1;
    renderStep();
    openView("applications");
    await loadApplications();
  } catch (error) {
    setWizardMessage(error.message, "status-error");
  } finally {
    submitAction.disabled = false;
  }
});

async function loadApplications() {
  applicationsBody.innerHTML = `<tr><td colspan="7">Loading applications...</td></tr>`;

  try {
    const items = await apiRequest("/applications", { method: "GET" });

    if (!items.length) {
      applicationsBody.innerHTML = `<tr><td colspan="7">No applications yet.</td></tr>`;
      updateStats([]);
      return;
    }

    applicationsBody.innerHTML = items.map((item) => `
      <tr>
        <td>${item.id}</td>
        <td>${item.fullName || item.studentName || "-"}</td>
        <td>${item.courseName}</td>
        <td>${item.departmentName}</td>
        <td>${item.status}</td>
        <td>${item.submittedAt ? new Date(item.submittedAt).toLocaleString() : "-"}</td>
        <td>${renderActions(item)}</td>
      </tr>
    `).join("");

    updateStats(items);
  } catch (error) {
    applicationsBody.innerHTML = `<tr><td colspan="7">${error.message}</td></tr>`;
  }
}

function updateStats(items) {
  const pending = items.filter((item) => item.status === "PENDING").length;
  const approved = items.filter((item) => item.status === "APPROVED").length;
  document.getElementById("total-applications").textContent = String(items.length);
  document.getElementById("pending-applications").textContent = String(pending);
  document.getElementById("approved-applications").textContent = String(approved);
}

function renderActions(item) {
  if (role === "ADMIN") {
    return `
      <div class="action-stack">
        <select data-id="${item.id}" class="status-select">
          <option value="PENDING" ${item.status === "PENDING" ? "selected" : ""}>PENDING</option>
          <option value="APPROVED" ${item.status === "APPROVED" ? "selected" : ""}>APPROVED</option>
          <option value="REJECTED" ${item.status === "REJECTED" ? "selected" : ""}>REJECTED</option>
        </select>
        <button class="ghost-button action-button" data-action="update" data-id="${item.id}">Update</button>
        <button class="ghost-button action-button" data-action="delete" data-id="${item.id}">Delete</button>
      </div>
    `;
  }

  return `<button class="ghost-button action-button" data-action="delete" data-id="${item.id}">Delete</button>`;
}

applicationsBody.addEventListener("click", async (event) => {
  const button = event.target.closest("button[data-action]");
  if (!button) {
    return;
  }

  const id = button.dataset.id;
  const action = button.dataset.action;

  try {
    if (action === "delete") {
      await apiRequest(`/applications/${id}`, { method: "DELETE" });
    }

    if (action === "update") {
      const select = document.querySelector(`select[data-id="${id}"]`);
      await apiRequest(`/applications/${id}/status`, {
        method: "PATCH",
        body: JSON.stringify({ status: select.value })
      });
    }

    await loadApplications();
  } catch (error) {
    setWizardMessage(error.message, "status-error");
  }
});

renderStep();
loadApplications();
