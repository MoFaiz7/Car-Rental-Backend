package com.carrentz.booking.service.impl;

import com.carrentz.pricing.client.impl.NotificationServiceImpl;
import com.carrentz.pricing.client.model.NotificationContent;
import com.carrentz.booking.entity.CarBooking;
import com.carrentz.booking.entity.DriverBooking;
// import com.CarRentz.entity.RentalBooking;
import com.carrentz.user.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

/**
 * Service responsible for handling all booking-related notifications.
 * Uses Unicode escapes for icons to prevent encoding issues.
 * Uses a professional HTML template for emails.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BookingNotificationService {

    private final NotificationServiceImpl notificationService;

    // Date Formatters
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

    // --- ICONS (Unicode Escaped for reliability) ---
    private static final String ICON_PARTY = "\uD83C\uDF89"; // 🎉
    private static final String ICON_CHECK = "\u2705"; // ✅
    private static final String ICON_CROSS = "\u274C"; // ❌
    private static final String ICON_FLAG = "\uD83C\uDFC1"; // 🏁
    private static final String ICON_CAR = "\uD83D\uDE96"; // 🚕
    private static final String ICON_DRIVER = "\uD83D\uDC68\u200D\u2708\uFE0F"; // 👨‍✈️

    // --- COLORS ---
    private static final String COLOR_PRIMARY = "#4F46E5"; // Indigo
    private static final String COLOR_SUCCESS = "#10B981"; // Green
    private static final String COLOR_DANGER = "#EF4444"; // Red
    private static final String COLOR_INFO = "#3B82F6"; // Blue

    // ==================== 1. CAR RIDE NOTIFICATIONS ====================

    public void sendBookingConfirmation(CarBooking booking, User user) {
        try {
            log.info("Sending booking confirmation for ID: {}", booking.getId());
            String pickupDate = booking.getStartTime().format(dateFormatter);
            String pickupTime = booking.getStartTime().format(timeFormatter);
            String bookingType = booking.getIsScheduled() ? "Scheduled" : "Instant";

            String emailHtml = buildEmail(
                    ICON_CAR,
                    COLOR_INFO,
                    "Booking Received",
                    "We have received your booking request.",
                    user.getFirstName(),
                    booking.getId(),
                    new String[][] {
                            { "Service", "Car Ride" },
                            { "Type", bookingType },
                            { "Vehicle", booking.getVehicle().getName() },
                            { "Pickup", pickupDate + " at " + pickupTime },
                            { "Location", booking.getPickupAddress() }
                    },
                    "Pending Admin Approval",
                    "You will receive a confirmation once an admin reviews your request.");

            String smsText = String.format("%s Booking #%s Received! %s | %s. Waiting for approval.",
                    ICON_CAR, booking.getId(), booking.getVehicle().getName(), pickupTime);

            send(user, "Ride Booking Received - #" + booking.getId(), emailHtml, smsText, "booking_confirmation");
        } catch (Exception e) {
            log.error("Error sending booking confirmation", e);
        }
    }

    public void sendBookingApproval(CarBooking booking, User user) {
        try {
            log.info("Sending booking approval for ID: {}", booking.getId());

            String emailHtml = buildEmail(
                    ICON_CHECK,
                    COLOR_SUCCESS,
                    "Booking Approved",
                    "Great news! Your ride has been confirmed.",
                    user.getFirstName(),
                    booking.getId(),
                    new String[][] {
                            { "Service", "Car Ride" },
                            { "Vehicle",
                                    booking.getVehicle().getName() + " (" + booking.getVehicle().getNumberPlate()
                                            + ")" },
                            { "Pickup Time", booking.getStartTime().format(timeFormatter) },
                            { "Status", "Driver Assigned" }
                    },
                    "Ready to go",
                    "Your driver details will be shared 15 minutes before pickup.");

            String smsText = String.format("%s Booking #%s APPROVED! Vehicle: %s. Get ready!",
                    ICON_CHECK, booking.getId(), booking.getVehicle().getName());

            send(user, ICON_CHECK + " Ride Approved - #" + booking.getId(), emailHtml, smsText, "booking_approval");
        } catch (Exception e) {
            log.error("Error sending booking approval", e);
        }
    }

    public void sendBookingCancellation(CarBooking booking, User user, String reason) {
        try {
            log.info("Sending cancellation for ID: {}", booking.getId());

            String emailHtml = buildEmail(
                    ICON_CROSS,
                    COLOR_DANGER,
                    "Booking Cancelled",
                    "Your booking has been cancelled.",
                    user.getFirstName(),
                    booking.getId(),
                    new String[][] {
                            { "Service", "Car Ride" },
                            { "Reason", reason },
                            { "Refund Status", "Initiated (if applicable)" }
                    },
                    "Refund Information",
                    "Any payments made will be refunded within 3-5 business days.");

            String smsText = String.format("%s Booking #%s CANCELLED. Reason: %s. Refund in 3-5 days.",
                    ICON_CROSS, booking.getId(), reason);

            send(user, ICON_CROSS + " Ride Cancelled - #" + booking.getId(), emailHtml, smsText,
                    "booking_cancellation");
        } catch (Exception e) {
            log.error("Error sending booking cancellation", e);
        }
    }

    public void sendRideCompletion(CarBooking booking, User user) {
        try {
            log.info("Sending ride completion for ID: {}", booking.getId());

            String emailHtml = buildEmail(
                    ICON_FLAG,
                    COLOR_PRIMARY,
                    "Ride Completed",
                    "You have arrived at your destination.",
                    user.getFirstName(),
                    booking.getId(),
                    new String[][] {
                            { "Drop-off", booking.getDropAddress() },
                            { "End Time", booking.getEndTime().format(timeFormatter) },
                            { "Total Fare", "Check App" }
                    },
                    "Thank You",
                    "Thanks for riding with CarRentz! Please rate your driver.");

            String smsText = String.format("%s Ride #%s Completed. Thanks for riding with CarRentz! Please rate us.",
                    ICON_FLAG, booking.getId());

            send(user, "Ride Completed - #" + booking.getId(), emailHtml, smsText, "ride_completed");
        } catch (Exception e) {
            log.error("Error sending ride completion", e);
        }
    }

    // ==================== 2. DRIVER HIRING NOTIFICATIONS ====================

    public void sendDriverBookingCreated(DriverBooking booking, User user) {
        try {
            log.info("Sending driver booking creation for ID: {}", booking.getId());
            String start = booking.getStartTime().format(dateFormatter) + " "
                    + booking.getStartTime().format(timeFormatter);

            String emailHtml = buildEmail(
                    ICON_DRIVER,
                    COLOR_INFO,
                    "Driver Requested",
                    "We received your request to hire a driver.",
                    user.getFirstName(),
                    booking.getId(),
                    new String[][] {
                            { "Service", "Professional Driver" },
                            { "Start Time", start },
                            { "Pickup", booking.getPickupAddress() },
                            { "Duration", "Based on usage" }
                    },
                    "Pending Approval",
                    "We are currently assigning the best driver for you.");

            String smsText = String.format("%s Driver Request #%s Received for %s.",
                    ICON_DRIVER, booking.getId(), start);

            send(user, "Driver Request Received - #" + booking.getId(), emailHtml, smsText, "driver_booking_created");
        } catch (Exception e) {
            log.error("Error sending driver booking creation", e);
        }
    }

    public void sendDriverBookingApproval(DriverBooking booking, User user) {
        try {
            log.info("Sending driver booking approval for ID: {}", booking.getId());
            String driverName = booking.getDriver().getFirstName() + " " + booking.getDriver().getLastName();

            String emailHtml = buildEmail(
                    ICON_CHECK,
                    COLOR_SUCCESS,
                    "Driver Confirmed",
                    "Your driver has been assigned.",
                    user.getFirstName(),
                    booking.getId(),
                    new String[][] {
                            { "Driver Name", driverName },
                            { "Contact", booking.getDriver().getContactNumber() },
                            { "Start Time", booking.getStartTime().format(timeFormatter) },
                            { "Pickup", booking.getPickupAddress() }
                    },
                    "Confirmed",
                    "Your driver will contact you shortly.");

            String smsText = String.format("%s Driver Confirmed! %s will be your driver. Contact: %s. Booking #%s.",
                    ICON_CHECK, driverName, booking.getDriver().getContactNumber(), booking.getId());

            send(user, ICON_CHECK + " Driver Assigned - #" + booking.getId(), emailHtml, smsText,
                    "driver_booking_approval");
        } catch (Exception e) {
            log.error("Error sending driver booking approval", e);
        }
    }

    // ==================== 3. RENTAL NOTIFICATIONS (Placeholders)
    // ====================

    public void sendRentalBookingCreated(Object rentalBooking, User user) {
        // Placeholder
    }

    public void sendRentalBookingApproval(Object rentalBooking, User user) {
        // Placeholder
    }

    // ==================== PRIVATE HELPERS ====================

    private void send(User user, String subject, String emailHtml, String smsText, String type) {
        NotificationContent content = new NotificationContent(type, subject, emailHtml, smsText);
        notificationService.sendNotification(user.getUsername(), user.getPhoneNumber(), content);
    }

    /**
     * Builds a responsive, styled HTML email with a professional card layout.
     */
    private String buildEmail(String icon, String themeColor, String title, String intro, String userName, Long id,
            String[][] details, String statusTitle, String statusDesc) {

        // Build rows for the details table
        StringBuilder rowsHtml = new StringBuilder();
        for (String[] row : details) {
            rowsHtml.append(String.format(
                    """
                                <tr>
                                    <td style="padding: 12px 0; border-bottom: 1px solid #e5e7eb; color: #6b7280; font-size: 14px; width: 40%%; vertical-align: top;">%s</td>
                                    <td style="padding: 12px 0; border-bottom: 1px solid #e5e7eb; color: #111827; font-size: 14px; font-weight: 500; text-align: right;">%s</td>
                                </tr>
                            """,
                    row[0], row[1]));
        }

        return String.format(
                """
                        <!DOCTYPE html>
                        <html>
                        <head>
                            <meta charset="UTF-8">
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <style>
                                body { font-family: 'Helvetica Neue', Helvetica, Arial, sans-serif; background-color: #f3f4f6; margin: 0; padding: 0; }
                                .container { max-width: 600px; margin: 20px auto; background-color: #ffffff; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 6px rgba(0,0,0,0.05); }
                                .header { background-color: %s; padding: 40px 20px; text-align: center; color: white; }
                                .content { padding: 30px; }
                                .card { background-color: #f9fafb; border-radius: 8px; padding: 20px; border: 1px solid #e5e7eb; margin: 20px 0; }
                                .cta-button { display: inline-block; background-color: %s; color: white; padding: 12px 24px; text-decoration: none; border-radius: 6px; font-weight: bold; font-size: 14px; margin-top: 20px; }
                                .footer { background-color: #f9fafb; padding: 20px; text-align: center; color: #9ca3af; font-size: 12px; border-top: 1px solid #e5e7eb; }
                            </style>
                        </head>
                        <body>
                            <div class="container">
                                <!-- Header Section with Icon and Title -->
                                <div class="header">
                                    <div style="font-size: 48px; margin-bottom: 10px;">%s</div>
                                    <h1 style="margin: 0; font-size: 24px; font-weight: bold; letter-spacing: 0.5px;">%s</h1>
                                </div>

                                <!-- Main Content -->
                                <div class="content">
                                    <p style="color: #374151; font-size: 16px; margin-bottom: 10px;">Hello <strong>%s</strong>,</p>
                                    <p style="color: #6b7280; font-size: 16px; line-height: 1.6; margin-top: 0;">%s</p>

                                    <!-- Booking Details Card -->
                                    <div class="card">
                                        <div style="font-size: 12px; text-transform: uppercase; color: #9ca3af; font-weight: bold; letter-spacing: 1px; margin-bottom: 5px;">Booking ID</div>
                                        <div style="font-size: 20px; font-weight: bold; color: #111827; margin-bottom: 15px;">#%s</div>
                                        <table style="width: 100%%; border-collapse: collapse;">
                                            %s
                                        </table>
                                    </div>

                                    <!-- Status/Info Section -->
                                    <div style="text-align: center; margin-top: 30px;">
                                        <h3 style="margin: 0; color: #111827; font-size: 16px;">%s</h3>
                                        <p style="color: #6b7280; font-size: 14px; margin-top: 5px;">%s</p>
                                        <a href="https://CarRentz.com" class="cta-button">Open App</a>
                                    </div>
                                </div>

                                <!-- Footer -->
                                <div class="footer">
                                    <p>&copy; 2025 CarRentz. All rights reserved.</p>
                                    <p>Need help? Contact support@carrentz.com</p>
                                </div>
                            </div>
                        </body>
                        </html>
                        """,
                themeColor, // Header background color
                themeColor, // Button background color
                icon, // Header Icon
                title, // Header Title
                userName, // User Name
                intro, // Intro Text
                id, // Booking ID
                rowsHtml.toString(), // The generated table rows
                statusTitle, // Status Heading
                statusDesc // Status Description
        );
    }
}