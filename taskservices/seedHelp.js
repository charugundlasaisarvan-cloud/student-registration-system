import mongoose from "mongoose";
import dotenv from "dotenv";
import { generateVector } from "./services/vectorService.js";

dotenv.config();

const helpSchema = new mongoose.Schema({
    question: String,
    answer: String,
    vector: [Number]
});

const HelpEmbedding = mongoose.model("HelpEmbedding", helpSchema, "help_embeddings");

const faqs = [
    {
        question: "How to create strong password",
        answer: "Use at least 8 characters with a mix of uppercase, lowercase, numbers, and special symbols (e.g., @, #, $, %). Avoid sequential numbers or personal names."
    },
    {
        question: "What is required for registration",
        answer: "You need to provide your phone number, date of birth, address, course details, department, current semester, guardian name, postal code, previous qualifications, and a statement of purpose."
    },
    {
        question: "What are the registration steps",
        answer: "The registration wizard has 4 steps: Step 1 collects personal details (phone, DOB, gender, address); Step 2 collects academic details (course, department, semester, enrollment year); Step 3 collects contact details (city, state, postal code, guardian); Step 4 collects qualification, statement of purpose, and account credentials."
    },
    {
        question: "Who reviews my student registration",
        answer: "Once submitted, your registration status is set to PENDING. An administrator reviews your statement of purpose and academic details to approve or reject the enrollment."
    },
    {
        question: "Can I update my details after submitting",
        answer: "No, details are locked upon submission. If you need to make changes, you must delete your current application (if allowed) and submit a new one, or contact support."
    }
];

async function seed() {
    try {
        console.log("Connecting to MongoDB...");
        await mongoose.connect(process.env.MONGODB_URI);
        console.log("Connected. Clearing old help embeddings...");
        await HelpEmbedding.deleteMany({});

        console.log("Generating vectors and seeding help Q&As...");
        for (const faq of faqs) {
            console.log(`Generating vector for: "${faq.question}"`);
            const vector = await generateVector(faq.question + " " + faq.answer);
            await HelpEmbedding.create({
                question: faq.question,
                answer: faq.answer,
                vector: vector
            });
        }

        console.log("Seeding complete!");
        process.exit(0);
    } catch (error) {
        console.error("Seeding failed:", error);
        process.exit(1);
    }
}

seed();
