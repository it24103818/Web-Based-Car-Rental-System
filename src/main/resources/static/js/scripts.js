document.addEventListener('DOMContentLoaded', function() {
    // Debounce function to limit frequent calls
    const debounce = (func, delay) => {
        let timeoutId;
        return (...args) => {
            clearTimeout(timeoutId);
            timeoutId = setTimeout(() => func.apply(null, args), delay);
        };
    };

    // Calculate total cost based on booking days
    const calculateCost = async () => {
        const carIdInput = document.getElementById('carId');
        const startDateInput = document.getElementById('startDate');
        const endDateInput = document.getElementById('endDate');
        const totalCostField = document.getElementById('totalCost');

        // Check if all required elements exist
        if (!carIdInput || !startDateInput || !endDateInput || !totalCostField) {
            console.warn('Missing required form elements for cost calculation');
            if (totalCostField) totalCostField.value = '';
            return;
        }

        const carId = parseInt(carIdInput.value);
        const startDate = startDateInput.value;
        const endDate = endDateInput.value;

        // Validate inputs
        if (!carId || !startDate || !endDate) {
            console.log('Required fields are empty:', { carId, startDate, endDate });
            totalCostField.value = '';
            return;
        }

        const start = new Date(startDate);
        const end = new Date(endDate);

        // Validate dates
        if (isNaN(start.getTime()) || isNaN(end.getTime())) {
            console.warn('Invalid date format:', { startDate, endDate });
            totalCostField.value = '';
            return;
        }

        if (end <= start) {
            console.warn('End date is before or same as start date');
            alert('End date must be after start date!');
            totalCostField.value = '';
            return;
        }

        try {
            // Fetch car details from the new JSON endpoint
            const response = await fetch(`/cars/${carId}`, {
                method: 'GET',
                headers: {
                    'Accept': 'application/json',
                    'Content-Type': 'application/json'
                }
            });

            if (!response.ok) {
                throw new Error(`HTTP error! Status: ${response.status}`);
            }

            const car = await response.json();
            if (!car || !car.pricePerDay) {
                throw new Error('Invalid car data: pricePerDay missing');
            }

            // Calculate days (minimum 1 day)
            const timeDiff = end.getTime() - start.getTime();
            const days = Math.max(1, Math.ceil(timeDiff / (1000 * 60 * 60 * 24)));
            const totalCost = car.pricePerDay * days;

            totalCostField.value = `$${totalCost.toFixed(2)} (${days} day${days > 1 ? 's' : ''})`;
            console.log('Total cost calculated:', {
                carId,
                carName: `${car.brand} ${car.model}`,
                days,
                pricePerDay: car.pricePerDay,
                totalCost
            });

        } catch (error) {
            console.error('Error fetching car price:', error);
            totalCostField.value = 'Error calculating cost';

            // Show user-friendly error message
            if (error.message.includes('404')) {
                alert('Selected car not found. Please select a valid car.');
            } else if (error.message.includes('pricePerDay')) {
                alert('Car pricing information unavailable.');
            }
        }
    };

    // Debounced version of calculateCost
    const debouncedCalculateCost = debounce(calculateCost, 500);

    // Function to attach event listeners for booking form
    const attachBookingFormListeners = () => {
        const carIdElement = document.getElementById('carId');
        const startDateElement = document.getElementById('startDate');
        const endDateElement = document.getElementById('endDate');

        if (carIdElement) {
            carIdElement.addEventListener('change', () => {
                console.log('Car selection changed:', carIdElement.value);
                debouncedCalculateCost();
            });
        }

        if (startDateElement) {
            startDateElement.addEventListener('change', () => {
                console.log('Start date changed:', startDateElement.value);
                debouncedCalculateCost();
            });
        }

        if (endDateElement) {
            endDateElement.addEventListener('input', () => {
                console.log('End date input:', endDateElement.value);
                debouncedCalculateCost();
            });
            endDateElement.addEventListener('change', () => {
                console.log('End date changed:', endDateElement.value);
                debouncedCalculateCost();
            });
        }
    };

    // Initialize booking form listeners if on booking creation page
    attachBookingFormListeners();

    // Additional form validations
    const validateBookingForm = () => {
        const startDateInput = document.getElementById('startDate');
        const endDateInput = document.getElementById('endDate');

        if (startDateInput && endDateInput) {
            const startDate = new Date(startDateInput.value);
            const endDate = new Date(endDateInput.value);
            const today = new Date();
            today.setHours(0, 0, 0, 0);

            // Prevent past dates for start date
            if (startDate < today) {
                startDateInput.setCustomValidity('Start date cannot be in the past');
            } else {
                startDateInput.setCustomValidity('');
            }

            // Ensure end date is after start date
            if (endDateInput.value && startDateInput.value && endDate <= startDate) {
                endDateInput.setCustomValidity('End date must be after start date');
            } else {
                endDateInput.setCustomValidity('');
            }
        }
    };

    // Attach validation listeners
    document.addEventListener('input', validateBookingForm);
    document.addEventListener('change', validateBookingForm);

    // Handle form submission validation
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', function(e) {
            const carId = document.getElementById('carId');
            const startDate = document.getElementById('startDate');
            const endDate = document.getElementById('endDate');
            const totalCost = document.getElementById('totalCost');

            if (carId && !carId.value) {
                e.preventDefault();
                alert('Please select a car');
                return;
            }

            if (startDate && !startDate.value) {
                e.preventDefault();
                alert('Please select a start date');
                return;
            }

            if (endDate && !endDate.value) {
                e.preventDefault();
                alert('Please select an end date');
                return;
            }

            if (totalCost && totalCost.value.includes('Error')) {
                e.preventDefault();
                alert('Please fix the cost calculation error before submitting');
                return;
            }
        });
    });

    // Enhance date picker UX
    const dateInputs = document.querySelectorAll('input[type="date"]');
    dateInputs.forEach(input => {
        input.addEventListener('focus', function() {
            if (!this.value) {
                this.value = new Date().toISOString().split('T')[0]; // Set to today
            }
        });
    });

    console.log('CarRentify script loaded successfully');
});