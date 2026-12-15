/**
 * ============================================================================
 * BankWise Frontend Module - Object-Oriented JavaScript (ES6 Classes)
 * Berkomunikasi secara asinkron (Fetch REST/JSON) dengan Backend Java Servlet.
 * Menerapkan konsep OOP lintas bahasa: Class, Encapsulation, Inheritance,
 * dan Polymorphism pada sisi Frontend.
 * ============================================================================
 */
(function () {
    "use strict";

    /**
     * HTTP Client berbasis OOP untuk memanggil JSON API pada Backend Java Servlet.
     */
    class BankWiseApiClient {
        constructor(contextPath) {
            this._contextPath = contextPath || "";
        }

        getContextPath() {
            return this._contextPath;
        }

        async postForm(endpoint, paramsObj) {
            const body = new URLSearchParams();
            Object.keys(paramsObj).forEach((key) => {
                body.append(key, paramsObj[key]);
            });
            const response = await fetch(this._contextPath + endpoint, {
                method: "POST",
                headers: {
                    "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8",
                    "Accept": "application/json"
                },
                body: body.toString()
            });
            return response.json();
        }

        async getJson(endpoint) {
            const response = await fetch(this._contextPath + endpoint, {
                method: "GET",
                headers: { "Accept": "application/json" }
            });
            return response.json();
        }
    }

    /**
     * Base class komponen UI Frontend (Superclass untuk seluruh widget interaktif).
     */
    class BaseUiWidget {
        constructor(containerId, apiClient) {
            this._container = document.getElementById(containerId);
            this._apiClient = apiClient;
        }

        isMounted() {
            return this._container !== null;
        }

        escapeHtml(value) {
            if (value === null || value === undefined) {
                return "";
            }
            return String(value)
                .replace(/&/g, "&amp;")
                .replace(/</g, "&lt;")
                .replace(/>/g, "&gt;")
                .replace(/"/g, "&quot;");
        }

        // Method polimorfik yang di-override oleh setiap subclass widget
        init() {
            // Diimplementasikan oleh subclass
        }
    }

    /**
     * Subclass Widget #1: Simulator Prediksi Minat Deposito Instan (What-If Analysis)
     * Membandingkan hasil prediksi Rule-Based vs Machine Learning secara real-time via JSON API.
     */
    class WhatIfSimulatorWidget extends BaseUiWidget {
        constructor(containerId, apiClient) {
            super(containerId, apiClient);
        }

        init() {
            if (!this.isMounted()) {
                return;
            }
            const form = this._container.querySelector("#whatIfForm");
            const outputBox = this._container.querySelector("#whatIfResult");
            if (!form || !outputBox) {
                return;
            }

            form.addEventListener("submit", async (evt) => {
                evt.preventDefault();
                outputBox.innerHTML = "<p style='color:#64748b; font-size:0.88rem;'>Memanggil Backend JSON API...</p>";

                const formData = new FormData(form);
                const payload = {};
                formData.forEach((value, key) => {
                    payload[key] = value;
                });
                payload.action = "apiSimulate";

                try {
                    const data = await this._apiClient.postForm("/reports", payload);
                    if (data.status !== "ok") {
                        outputBox.innerHTML =
                            "<div class='alert alert-error' style='margin:0;'><strong>[" +
                            this.escapeHtml(data.errorCode || "ERROR") + "]</strong> " +
                            this.escapeHtml(data.message) + "</div>";
                        return;
                    }
                    outputBox.innerHTML = this._buildComparisonHtml(data);
                } catch (err) {
                    outputBox.innerHTML =
                        "<div class='alert alert-error' style='margin:0;'>Gagal menghubungi API: " +
                        this.escapeHtml(err.message) + "</div>";
                }
            });
        }

        _buildModelCardHtml(modelObj) {
            const pct = (modelObj.probability * 100).toFixed(1);
            const pot = modelObj.potential;
            const badgeClass = pot === "TINGGI" ? "badge-high"
                : (pot === "SEDANG" ? "badge-medium" : "badge-low");
            const subBadge = modelObj.subscribe
                ? "<span class='badge badge-primary'>TERTARIK (YA)</span>"
                : "<span class='badge badge-neutral'>TIDAK</span>";

            return (
                "<div style='background:#f8fafc; border:1px solid #e2e8f0; border-radius:10px; padding:0.95rem;'>" +
                    "<div style='font-size:0.8rem; font-weight:700; color:#334155; margin-bottom:0.45rem;'>" +
                        this.escapeHtml(modelObj.modelName) +
                    "</div>" +
                    "<div style='font-size:1.5rem; font-weight:800; color:#0f172a; margin-bottom:0.35rem;'>" +
                        pct + "%" +
                    "</div>" +
                    "<div class='prob-bar-track' style='width:100%; margin-bottom:0.55rem;'>" +
                        "<div class='prob-bar-fill' style='width:" + Math.round(modelObj.probability * 100) + "%;'></div>" +
                    "</div>" +
                    "<div style='display:flex; gap:0.4rem; flex-wrap:wrap;'>" +
                        subBadge +
                        "<span class='badge " + badgeClass + "'>Potensi " + this.escapeHtml(pot) + "</span>" +
                    "</div>" +
                "</div>"
            );
        }

        _buildComparisonHtml(data) {
            let mlHtml;
            if (data.mlTrained && data.machineLearning) {
                mlHtml = this._buildModelCardHtml(data.machineLearning);
            } else {
                mlHtml =
                    "<div style='background:#fffbeb; border:1px solid #fde68a; border-radius:10px; padding:0.95rem; font-size:0.84rem; color:#92400e;'>" +
                        "<strong>Machine Learning Belum Dilatih</strong><br>" +
                        "Latih model terlebih dahulu melalui akun Admin untuk melihat perbandingan skor ML secara langsung." +
                    "</div>";
            }

            return (
                "<div style='font-size:0.8rem; color:#64748b; margin-bottom:0.6rem;'>" +
                    "Kelompok Usia Nasabah: <strong>" + this.escapeHtml(data.ageGroup) + "</strong> (Respons REST JSON)" +
                "</div>" +
                "<div class='grid-2' style='gap:0.85rem;'>" +
                    this._buildModelCardHtml(data.ruleBased) +
                    mlHtml +
                "</div>"
            );
        }
    }

    /**
     * Subclass Widget #2: Visualisasi Grafik Batang Komparasi Model via JSON API
     */
    class ModelComparisonChartWidget extends BaseUiWidget {
        constructor(containerId, apiClient) {
            super(containerId, apiClient);
        }

        async init() {
            if (!this.isMounted()) {
                return;
            }
            try {
                const data = await this._apiClient.getJson("/models?action=apiEvaluation");
                if (data.status !== "ok" || !data.models || data.models.length === 0) {
                    return;
                }
                this._renderBars(data.models);
            } catch (ignored) {
                // Abaikan bila endpoint belum dipanggil
            }
        }

        _renderBars(models) {
            const metrics = [
                { key: "accuracy", label: "Accuracy", color: "#2563eb" },
                { key: "precision", label: "Precision", color: "#059669" },
                { key: "recall", label: "Recall", color: "#d97706" },
                { key: "f1Score", label: "F1-Score", color: "#7c3aed" }
            ];

            let html = "<div class='grid-2' style='gap:1rem;'>";
            metrics.forEach((m) => {
                html += "<div style='background:#f8fafc; border:1px solid #e2e8f0; border-radius:10px; padding:0.9rem 1rem;'>";
                html += "<div style='font-weight:700; font-size:0.86rem; margin-bottom:0.55rem; color:#1e293b;'>" + m.label + "</div>";
                models.forEach((mod) => {
                    const pct = (mod[m.key] * 100).toFixed(2);
                    html +=
                        "<div style='margin-bottom:0.45rem;'>" +
                            "<div style='display:flex; justify-content:space-between; font-size:0.78rem; margin-bottom:0.18rem;'>" +
                                "<span>" + this.escapeHtml(mod.modelName) + "</span>" +
                                "<strong>" + pct + "%</strong>" +
                            "</div>" +
                            "<div style='height:9px; background:#e2e8f0; border-radius:999px; overflow:hidden;'>" +
                                "<div style='height:100%; width:" + Math.min(100, Math.round(mod[m.key] * 100)) + "%; background:" + m.color + "; border-radius:999px;'></div>" +
                            "</div>" +
                        "</div>";
                });
                html += "</div>";
            });
            html += "</div>";
            this._container.innerHTML = html;
        }
    }

    // Bootstrap seluruh widget OOP saat DOM selesai dimuat
    document.addEventListener("DOMContentLoaded", function () {
        const ctxMeta = document.body.getAttribute("data-context-path") || "";
        const apiClient = new BankWiseApiClient(ctxMeta);

        const widgets = [
            new WhatIfSimulatorWidget("whatIfSimulatorWidget", apiClient),
            new ModelComparisonChartWidget("apiEvalChartWidget", apiClient)
        ];

        // Eksekusi polimorfik init() pada seluruh komponen UI
        widgets.forEach((widget) => widget.init());
    });
})();
