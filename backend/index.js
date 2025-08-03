// require('dotenv').config(); // Commented out for now
const express = require('express');
const app = express();
const nodemailer = require('nodemailer');
const multer = require('multer');
const upload = multer({ dest: '/tmp' });

// Middleware to parse JSON and URL-encoded data
app.use(express.json());
app.use(express.urlencoded({ extended: true }));

app.post('/sendForm', upload.single('image'), async (req, res) => {
    console.log('=== NEW FORM SUBMISSION RECEIVED ===');
    console.log('Timestamp:', new Date().toISOString());
    console.log('Received form data:', req.body);
    console.log('Received file:', req.file);
    console.log('Headers:', req.headers);
    
    // Extract form fields - they should be available in req.body
    const name = req.body.name || 'Not provided';
    const location = req.body.location || 'Not provided';
    const details = req.body.details || 'Not provided';
    const email = req.body.email || 'Not provided';
    const image = req.file;

    // Set up nodemailer transporter (Gmail example)
    let transporter = nodemailer.createTransport({
        service: 'gmail',
        auth: {
            user: process.env.GMAIL_USER || 'test@example.com', // Set this in your environment
            pass: process.env.GMAIL_PASS || 'testpass'  // Set this in your environment
        }
    });

    // Create nicely formatted HTML email content
    const emailHtml = `
    <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; border: 1px solid #ddd;">
        <div style="background-color: #d32f2f; color: white; padding: 20px; text-align: center;">
            <h1 style="margin: 0; font-size: 24px;">🚨 URGENT: COMPLAINT RAISED</h1>
            <h2 style="margin: 10px 0 0 0; font-size: 18px;">PLEASE RESOLVE AT EARLIEST</h2>
        </div>
        
        <div style="padding: 20px;">
            <h3 style="color: #333;">Dear Maintenance Team,</h3>
            
            <p style="color: #555; line-height: 1.6;">A new complaint has been raised through the <strong>ATR3 mobile application</strong>. Please review the details below and take necessary action as soon as possible.</p>
            
            <div style="background-color: #f5f5f5; border-left: 4px solid #d32f2f; padding: 15px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: #d32f2f;">📋 COMPLAINT DETAILS</h3>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #d32f2f;">👤 Reported By:</span> ${name}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #d32f2f;">📍 Location:</span> ${location}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #d32f2f;">📝 Description:</span> ${details}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #d32f2f;">📧 Email:</span> ${email}
                </div>
            </div>
            
            <p style="color: #d32f2f; font-weight: bold; font-size: 16px;">⚠️ Please prioritize this issue and provide an update on the resolution status.</p>
        </div>
        
        <div style="background-color: #f5f5f5; padding: 15px; text-align: center; border-top: 1px solid #ddd;">
            <p style="margin: 0; color: #666;">
                <strong>Best regards,</strong><br>
                ATR3 System
            </p>
        </div>
    </div>
    `;

    // Plain text version as fallback
    const emailText = `
URGENT: COMPLAINT RAISED - PLEASE RESOLVE AT EARLIEST

Dear Maintenance Team,

A new complaint has been raised through the ATR3 mobile application. Please review the details below and take necessary action as soon as possible.

COMPLAINT DETAILS:
═══════════════════════════════════════════════════════════════

👤 Reported By: ${name}
📍 Location: ${location}
📝 Description: ${details}
📧 Email: ${email}

═══════════════════════════════════════════════════════════════

Please prioritize this issue and provide an update on the resolution status.

Best regards,
ATR3 System
`;

    let mailOptions = {
        from: process.env.GMAIL_USER,
        to: 'rbssajjan@gmail.com', // Send to this address
        subject: '🚨 URGENT: New Complaint Raised - ATR3 System',
        text: emailText, // Plain text fallback
        html: emailHtml, // HTML version for better formatting
        attachments: image ? [{ path: image.path, filename: image.originalname }] : []
    };

    try {
        // Check if email credentials are configured
        if (!process.env.GMAIL_USER || !process.env.GMAIL_PASS) {
            console.log('Email credentials not configured - skipping email send');
            console.log('Form data received successfully:', { name, location, details, hasImage: !!image });
            res.json({ 
                success: true, 
                message: 'Form received successfully! Email not sent due to missing credentials.',
                data: { name, location, details, hasImage: !!image }
            });
            return;
        }
        
        await transporter.sendMail(mailOptions);
        console.log('Email sent successfully');
        res.json({ success: true, message: 'Email sent!' });
    } catch (err) {
        console.error('Email send error:', err);
        res.status(500).json({ success: false, error: err.message });
    }
});

// Endpoint to send solved email confirmation
app.post('/sendSolvedEmail', async (req, res) => {
    console.log('=== SOLVED EMAIL REQUEST RECEIVED ===');
    console.log('Timestamp:', new Date().toISOString());
    console.log('Received data:', req.body);
    
    const { email, name, section, details } = req.body;
    
    // Set up nodemailer transporter
    let transporter = nodemailer.createTransport({
        service: 'gmail',
        auth: {
            user: process.env.GMAIL_USER,
            pass: process.env.GMAIL_PASS
        }
    });
    
    // Create solved email content
    const solvedEmailHtml = `
    <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; border: 1px solid #ddd;">
        <div style="background-color: #4CAF50; color: white; padding: 20px; text-align: center;">
            <h1 style="margin: 0; font-size: 24px;">✅ COMPLAINT RESOLVED</h1>
            <h2 style="margin: 10px 0 0 0; font-size: 18px;">Your issue has been addressed</h2>
        </div>
        
        <div style="padding: 20px;">
            <h3 style="color: #333;">Dear ${name},</h3>
            
            <p style="color: #555; line-height: 1.6;">Good news! Your complaint has been successfully resolved by our maintenance team.</p>
            
            <div style="background-color: #f5f5f5; border-left: 4px solid #4CAF50; padding: 15px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: #4CAF50;">📋 RESOLVED COMPLAINT DETAILS</h3>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #4CAF50;">🏢 Department:</span> ${section}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #4CAF50;">📍 Location:</span> ${location}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #4CAF50;">📝 Issue:</span> ${details}
                </div>
            </div>
            
            <p style="color: #4CAF50; font-weight: bold; font-size: 16px;">✅ Your issue has been resolved. Thank you for your patience!</p>
        </div>
        
        <div style="background-color: #f5f5f5; padding: 15px; text-align: center; border-top: 1px solid #ddd;">
            <p style="margin: 0; color: #666;">
                <strong>Best regards,</strong><br>
                ATR3 Maintenance Team
            </p>
        </div>
    </div>
    `;
    
    const solvedEmailText = `
COMPLAINT RESOLVED - Your issue has been addressed

Dear ${name},

Good news! Your complaint has been successfully resolved by our maintenance team.

RESOLVED COMPLAINT DETAILS:
═══════════════════════════════════════════════════════════════

🏢 Department: ${section}
📍 Location: ${location}
📝 Issue: ${details}

═══════════════════════════════════════════════════════════════

Your issue has been resolved. Thank you for your patience!

Best regards,
ATR3 Maintenance Team
`;
    
    let mailOptions = {
        from: process.env.GMAIL_USER,
        to: email,
        subject: '✅ RESOLVED: Your complaint has been addressed - ATR3 System',
        text: solvedEmailText,
        html: solvedEmailHtml
    };
    
    try {
        if (!process.env.GMAIL_USER || !process.env.GMAIL_PASS) {
            console.log('Email credentials not configured - skipping solved email send');
            res.json({ 
                success: true, 
                message: 'Solved email not sent due to missing credentials.',
                data: { email, name, section, details }
            });
            return;
        }
        
        await transporter.sendMail(mailOptions);
        console.log('Solved email sent successfully');
        res.json({ success: true, message: 'Solved email sent!' });
    } catch (err) {
        console.error('Solved email send error:', err);
        res.status(500).json({ success: false, error: err.message });
    }
});

// Endpoint to send reminder email to principal
app.post('/sendReminderEmail', async (req, res) => {
    console.log('=== REMINDER EMAIL REQUEST RECEIVED ===');
    console.log('Timestamp:', new Date().toISOString());
    console.log('Received data:', req.body);
    
    const { name, email, section, details, location } = req.body;
    
    // Set up nodemailer transporter
    let transporter = nodemailer.createTransport({
        service: 'gmail',
        auth: {
            user: process.env.GMAIL_USER,
            pass: process.env.GMAIL_PASS
        }
    });
    
    // Create reminder email content
    const reminderEmailHtml = `
    <div style="font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; border: 1px solid #ddd;">
        <div style="background-color: #FF9800; color: white; padding: 20px; text-align: center;">
            <h1 style="margin: 0; font-size: 24px;">⏰ REMINDER: Pending Complaint</h1>
            <h2 style="margin: 10px 0 0 0; font-size: 18px;">24+ hours without resolution</h2>
        </div>
        
        <div style="padding: 20px;">
            <h3 style="color: #333;">Dear Principal,</h3>
            
            <p style="color: #555; line-height: 1.6;">This is an automated reminder about a complaint that has been pending for more than 24 hours and requires your attention.</p>
            
            <div style="background-color: #f5f5f5; border-left: 4px solid #FF9800; padding: 15px; margin: 20px 0;">
                <h3 style="margin: 0 0 15px 0; color: #FF9800;">📋 PENDING COMPLAINT DETAILS</h3>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #FF9800;">👤 Reported By:</span> ${name}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #FF9800;">📧 Email:</span> ${email}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #FF9800;">🏢 Department:</span> ${section}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #FF9800;">📍 Location:</span> ${location}
                </div>
                
                <div style="margin: 10px 0;">
                    <span style="font-weight: bold; color: #FF9800;">📝 Issue:</span> ${details}
                </div>
            </div>
            
            <p style="color: #FF9800; font-weight: bold; font-size: 16px;">⚠️ Please ensure this complaint is addressed promptly.</p>
        </div>
        
        <div style="background-color: #f5f5f5; padding: 15px; text-align: center; border-top: 1px solid #ddd;">
            <p style="margin: 0; color: #666;">
                <strong>Best regards,</strong><br>
                ATR3 Automated System
            </p>
        </div>
    </div>
    `;
    
    const reminderEmailText = `
REMINDER: Pending Complaint - 24+ hours without resolution

Dear Principal,

This is an automated reminder about a complaint that has been pending for more than 24 hours and requires your attention.

PENDING COMPLAINT DETAILS:
═══════════════════════════════════════════════════════════════

👤 Reported By: ${name}
📧 Email: ${email}
🏢 Department: ${section}
📍 Location: ${location}
📝 Issue: ${details}

═══════════════════════════════════════════════════════════════

Please ensure this complaint is addressed promptly.

Best regards,
ATR3 Automated System
`;
    
    let mailOptions = {
        from: process.env.GMAIL_USER,
        to: 'principal@atria.edu.in', // Principal's email
        subject: '⏰ REMINDER: Pending complaint requires attention - ATR3 System',
        text: reminderEmailText,
        html: reminderEmailHtml
    };
    
    try {
        if (!process.env.GMAIL_USER || !process.env.GMAIL_PASS) {
            console.log('Email credentials not configured - skipping reminder email send');
            res.json({ 
                success: true, 
                message: 'Reminder email not sent due to missing credentials.',
                data: { name, email, section, details, location }
            });
            return;
        }
        
        await transporter.sendMail(mailOptions);
        console.log('Reminder email sent successfully');
        res.json({ success: true, message: 'Reminder email sent!' });
    } catch (err) {
        console.error('Reminder email send error:', err);
        res.status(500).json({ success: false, error: err.message });
    }
});

app.listen(3000, () => console.log('Server running on port 3000')); 