package Graphs;

/**
 * TREATMENT RECOMMENDATIONS
 * 
 * This class provides specific agricultural advice based on:
 *The disease detected (Blight, Rust, or Gray Spot)
 *How severe the infection is (contamination percentage)
 * 
 * Recommendations include:
 *
 *Application timing (e.g., "repeat every 14 days")
 *Cultural practices (e.g., "destroy infected debris", "crop rotation")
 * 
 * Mild (<30%) → Basic protective fungicides
 * Moderate (30-65%) → Stronger systemic fungicides
 * Severe (>65%) → Emergency chemicals + destroy debris + crop rotation
 */
public class Recommendations {

    /**
     * Returns treatment recommendations for a given disease and severity.
     * 
     * @param diseaseCode The disease (from Classifier constants)
     * @param contaminationPct How much of the leaf is infected (0-100)
     * @return An array of 2 ,3 recommendation strings
     */
    public static String[] recommend(String diseaseCode, double contaminationPct) {

        if (Classifier.HEALTHY.equals(diseaseCode) || contaminationPct < 1.0) {
            return new String[]{
                "Leaf looks healthy — no treatment needed.",
                "Keep monitoring weekly for early disease signs.",
                "Maintain balanced fertilisation to sustain leaf vigour."
            };
        }

        String tier = tier(contaminationPct);

        switch (diseaseCode) {

            case Classifier.NORTHERN_BLIGHT:
                return blightTreatments(tier);

            case Classifier.COMMON_RUST:
                return rustTreatments(tier);

            case Classifier.GRAY_LEAF_SPOT:
                return graySpotTreatments(tier);

            default:
                return new String[]{
                    "Apply a broad-spectrum fungicide as a precaution.",
                    "Consult your local agricultural extension office.",
                    "Remove and dispose of heavily infected leaves."
                };
        }
    }

    private static String[] blightTreatments(String tier) {
        if ("mild".equals(tier)) {
            return new String[]{
                "Apply mancozeb (2.5 kg/ha) as a foliar spray — repeat every 14 days.",
                "Remove infected lower leaves to slow spore spread.",
                "Ensure row spacing is wide enough for good air circulation."
            };
        }
        if ("moderate".equals(tier)) {
            return new String[]{
                "Switch to a systemic fungicide: propiconazole 0.5 L/ha or azoxystrobin 1 L/ha.",
                "Add a potassium silicate foliar spray (2 kg/ha) to strengthen leaf tissue.",
                "Re-apply in 14 days if humidity stays above 80%."
            };
        }
        return new String[]{
            "Emergency application: trifloxystrobin + propiconazole (0.75 L/ha) every 10 days.",
            "Do not compost infected debris — destroy it to prevent inoculum carry-over.",
            "Plan a 2-year corn-free rotation with soybean or groundnut after harvest."
        };
    }

    private static String[] rustTreatments(String tier) {
        if ("mild".equals(tier)) {
            return new String[]{
                "Apply tebuconazole (0.75 L/ha) at VT/R1 growth stage.",
                "Scout every 5 days during tasselling — rust spreads fast in warm, humid weather.",
                "Improve canopy airflow by thinning plant density where possible."
            };
        }
        if ("moderate".equals(tier)) {
            return new String[]{
                "Apply strobilurin + triazole mix (e.g. Headline AMP 0.5 L/ha).",
                "Spray foliar potassium sulphate (K2SO4, 2%) to slow urediniospore germination.",
                "Follow up in 10-14 days if conditions stay warm and humid."
            };
        }
        return new String[]{
            "Urgent FRAC Group 3 + Group 11 tank mix — apply every 7 days until pustules stop erupting.",
            "Remove and bag heavily infected leaves before spraying to reduce spore load.",
            "Plant rust-resistant varieties (e.g. SC403) next season to prevent recurrence."
        };
    }

    private static String[] graySpotTreatments(String tier) {
        if ("mild".equals(tier)) {
            return new String[]{
                "Apply azoxystrobin (1 L/ha) at first rectangular grey lesion detection.",
                "Switch to drip or furrow irrigation — wet foliage extends the infection window.",
                "Minimise tillage to avoid bringing Cercospora spores to the surface."
            };
        }
        if ("moderate".equals(tier)) {
            return new String[]{
                "Apply pyraclostrobin + propiconazole tank mix at R1 stage.",
                "Repeat at R3 if forecast shows more than 12 hours of dew per day.",
                "Avoid late excess nitrogen — lush growth makes the canopy more susceptible."
            };
        }
        return new String[]{
            "Urgent flutriafol application (0.6 L/ha) — GLS can cause up to 50% yield loss.",
            "Follow up with a strobilurin within 10 days for residual protection.",
            "Remove all crop residue after harvest — GLS overwinters in surface debris."
        };
    }

    private static String tier(double pct) {
        if (pct < 30) return "mild";
        if (pct < 65) return "moderate";
        return              "severe";
    }
}