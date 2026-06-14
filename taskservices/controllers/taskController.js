import express from "express";
import * as taskService from '../services/taskService.js';
import { generateVector } from '../services/vectorService.js';

const router = express.Router();

router.post("/createtask", async (req, res) => {
    const response = await taskService.createTask(req.body, req.headers["token"]);
    res.json(response);
});

router.get("/getalltasks/:PAGE/:SIZE", async (req, res) => {
    const { PAGE, SIZE } = req.params;

    const response = await taskService.getAllTasks(
        PAGE,
        SIZE,
        req.headers["token"]
    );

    res.json(response);
});

router.get("/vectorsearch/:KEY", async (req, res) => {
    const { KEY } = req.params;

    const response = await taskService.vectorSearch(
        KEY,
        req.headers["token"]
    );

    res.json(response);
});

router.get("/gettask/:ID", async (req, res) => {
    const { ID } = req.params;

    const response = await taskService.getTask(
        ID,
        req.headers["token"]
    );

    res.json(response);
});

router.put("/updatetask/:ID", async (req, res) => {
    const { ID } = req.params;

    const response = await taskService.updateTask(
        ID,
        req.body,
        req.headers["token"]
    );

    res.json(response);
});

router.delete("/deletetask/:ID", async (req, res) => {
    const { ID } = req.params;

    const response = await taskService.deleteTask(
        ID,
        req.headers["token"]
    );

    res.json(response);
});

router.post("/vector", async (req, res) => {
    try {
        const { text } = req.body;
        if (!text) {
            return res.status(400).json({ error: "Text is required" });
        }
        const vector = await generateVector(text);
        res.json({ vector });
    } catch (e) {
        res.status(500).json({ error: e.message });
    }
});

export default router;