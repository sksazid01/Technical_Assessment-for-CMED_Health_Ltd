// Delete Confirmation
function confirmDelete() {
    return confirm('Are you sure you want to delete this prescription? This action cannot be undone.');
}

// Form Validation
function validateForm() {
    const prescriptionDate = document.getElementById('prescriptionDate').value;
    const patientName = document.getElementById('patientName').value.trim();
    const patientAge = parseInt(document.getElementById('patientAge').value);
    const patientGender = document.getElementById('patientGender').value;

    // Validate prescription date
    if (!prescriptionDate) {
        alert('Prescription date is required.');
        return false;
    }

    const selectedDate = new Date(prescriptionDate);
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    if (selectedDate > today) {
        alert('Prescription date cannot be in the future.');
        return false;
    }

    // Validate patient name
    if (!patientName) {
        alert('Patient name is required.');
        return false;
    }

    if (patientName.length < 2 || patientName.length > 100) {
        alert('Patient name must be between 2 and 100 characters.');
        return false;
    }

    // Validate patient age
    if (isNaN(patientAge)) {
        alert('Patient age must be a valid number.');
        return false;
    }

    if (patientAge < 0 || patientAge > 150) {
        alert('Patient age must be between 0 and 150.');
        return false;
    }

    // Validate patient gender
    if (!patientGender) {
        alert('Patient gender is required.');
        return false;
    }

    // Validate next visit date if provided
    const nextVisitDate = document.getElementById('nextVisitDate').value;
    if (nextVisitDate) {
        const nextVisit = new Date(nextVisitDate);
        if (nextVisit < selectedDate) {
            alert('Next visit date cannot be before prescription date.');
            return false;
        }
    }

    return true;
}

// Real-time validation feedback
document.addEventListener('DOMContentLoaded', function() {
    const patientNameInput = document.getElementById('patientName');
    const patientAgeInput = document.getElementById('patientAge');
    const prescriptionDateInput = document.getElementById('prescriptionDate');
    const nextVisitDateInput = document.getElementById('nextVisitDate');

    // Set dynamic constraints for date inputs
    if (prescriptionDateInput) {
        // Max prescription date is today
        const todayStr = new Date().toISOString().split('T')[0];
        prescriptionDateInput.setAttribute('max', todayStr);
    }

    if (nextVisitDateInput && prescriptionDateInput) {
        // Keep nextVisit min in sync with prescription date
        const syncNextVisitMin = () => {
            if (prescriptionDateInput.value) {
                nextVisitDateInput.setAttribute('min', prescriptionDateInput.value);
            } else {
                nextVisitDateInput.removeAttribute('min');
            }
        };
        syncNextVisitMin();
        prescriptionDateInput.addEventListener('change', syncNextVisitMin);
    }

    if (patientNameInput) {
        patientNameInput.addEventListener('input', function() {
            const value = this.value.trim();
            if (value.length > 0 && (value.length < 2 || value.length > 100)) {
                this.style.borderColor = '#dc3545';
            } else {
                this.style.borderColor = value.length >= 2 ? '#28a745' : '#ddd';
            }
        });
    }

    if (patientAgeInput) {
        patientAgeInput.addEventListener('input', function() {
            const value = parseInt(this.value);
            if (!isNaN(value)) {
                if (value < 0 || value > 150) {
                    this.style.borderColor = '#dc3545';
                } else {
                    this.style.borderColor = '#28a745';
                }
            } else {
                this.style.borderColor = '#ddd';
            }
        });
    }

    if (prescriptionDateInput) {
        prescriptionDateInput.addEventListener('change', function() {
            const selectedDate = new Date(this.value);
            const today = new Date();
            today.setHours(0, 0, 0, 0);

            if (selectedDate > today) {
                this.style.borderColor = '#dc3545';
                alert('Prescription date cannot be in the future.');
            } else {
                this.style.borderColor = '#28a745';
            }
        });
    }

    if (nextVisitDateInput && prescriptionDateInput) {
        // Validate on blur (when user finishes entering the date)
        nextVisitDateInput.addEventListener('blur', function() {
            // Only validate if both dates are completely filled
            if (this.value && prescriptionDateInput.value) {
                const nextVisit = new Date(this.value);
                const prescriptionDate = new Date(prescriptionDateInput.value);

                if (nextVisit < prescriptionDate) {
                    this.style.borderColor = '#dc3545';
                    alert('Next visit date cannot be before prescription date.');
                } else {
                    this.style.borderColor = '#28a745';
                }
            } else if (this.value) {
                // Date is filled but valid
                this.style.borderColor = '#28a745';
            } else {
                // No date entered (optional field)
                this.style.borderColor = '#ddd';
            }
        });

        // Also validate when prescription date changes
        prescriptionDateInput.addEventListener('change', function() {
            if (nextVisitDateInput.value && this.value) {
                const nextVisit = new Date(nextVisitDateInput.value);
                const prescriptionDate = new Date(this.value);

                if (nextVisit < prescriptionDate) {
                    nextVisitDateInput.style.borderColor = '#dc3545';
                } else {
                    nextVisitDateInput.style.borderColor = '#28a745';
                }
            }
        });
    }

    // Auto-hide alerts after 5 seconds
    const alerts = document.querySelectorAll('.alert');
    alerts.forEach(alert => {
        setTimeout(() => {
            alert.style.opacity = '0';
            alert.style.transition = 'opacity 0.5s';
            setTimeout(() => {
                alert.style.display = 'none';
            }, 500);
        }, 5000);
    });
});
