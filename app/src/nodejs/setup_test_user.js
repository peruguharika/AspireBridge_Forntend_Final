const mongoose = require('mongoose');
const bcrypt = require('bcryptjs');
require('dotenv').config();

const User = require('./models/User');

async function setupTestUser() {
    try {
        await mongoose.connect(process.env.MONGODB_URI);
        console.log('✅ Connected to MongoDB');

        // Check if test user exists
        const testEmail = 'test@aspirebridge.com';
        let testUser = await User.findOne({ email: testEmail });

        if (testUser) {
            console.log('✅ Test user already exists');
            console.log('Email:', testEmail);
            console.log('Password: test123');
            console.log('UserType:', testUser.userType);
            console.log('Approved:', testUser.approved);
        } else {
            // Create test user
            console.log('Creating new test user...');
            testUser = new User({
                name: 'Test Aspirant',
                email: testEmail,
                password: 'test123',
                userType: 'aspirant',
                phone: '1234567890',
                examCategory: 'SSC',
                examSubCategory: 'SSC CGL',
                approved: true,
                approvalStatus: 'approved',
                otpVerified: true
            });

            await testUser.save();
            console.log('✅ Test user created successfully!');
            console.log('Email:', testEmail);
            console.log('Password: test123');
        }

        // Test password comparison
        const isMatch = await testUser.comparePassword('test123');
        console.log('\n🔐 Password Test:', isMatch ? '✅ PASS' : '❌ FAIL');

        // List all users
        const allUsers = await User.find().select('email userType approved').limit(10);
        console.log('\n📋 All Users in Database:');
        allUsers.forEach((user, index) => {
            console.log(`${index + 1}. ${user.email} (${user.userType}) - Approved: ${user.approved}`);
        });

        console.log('\n✅ Setup complete!');
        console.log('\n📱 Use these credentials to login:');
        console.log('Email: test@aspirebridge.com');
        console.log('Password: test123');

        process.exit(0);
    } catch (error) {
        console.error('❌ Error:', error);
        process.exit(1);
    }
}

setupTestUser();
