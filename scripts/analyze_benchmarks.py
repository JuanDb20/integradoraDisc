import pandas as pd
import matplotlib.pyplot as plt
import os

# --------------------------------------------
# CONFIG
# --------------------------------------------

RESULTS_DIR = "../benchmark_results"
OUTPUT_DIR = "../benchmark_results/plots"

if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

# --------------------------------------------
# LOAD CSV RESULTS
# --------------------------------------------

def load_results():
    csv_path = os.path.join(RESULTS_DIR, "results.csv")
    if not os.path.exists(csv_path):
        raise FileNotFoundError("No se encontró results.csv en benchmark_results/")

    df = pd.read_csv(csv_path)
    return df


# --------------------------------------------
# PLOTS
# --------------------------------------------

def plot_insert_time(df):
    plt.figure()
    for key_type in df["keyType"].unique():
        subset = df[df["keyType"] == key_type]
        plt.plot(subset["recordsProcessed"], subset["avgInsertTime"], label=key_type)

    plt.xlabel("Número de registros")
    plt.ylabel("Tiempo promedio de inserción (ms)")
    plt.title("Comparación: tiempo de inserción vs tamaño de dataset")
    plt.legend()
    plt.savefig(os.path.join(OUTPUT_DIR, "insert_time.png"))
    plt.close()


def plot_search_time(df):
    plt.figure()
    for key_type in df["keyType"].unique():
        subset = df[df["keyType"] == key_type]
        plt.plot(subset["recordsProcessed"], subset["avgSearchTime"], label=key_type)

    plt.xlabel("Número de registros")
    plt.ylabel("Tiempo promedio de búsqueda (ms)")
    plt.title("Comparación: tiempo de búsqueda vs tamaño de dataset")
    plt.legend()
    plt.savefig(os.path.join(OUTPUT_DIR, "search_time.png"))
    plt.close()


def plot_by_degree(df):
    plt.figure()
    for t in df["minDegree"].unique():
        subset = df[df["minDegree"] == t]
        plt.plot(subset["recordsProcessed"], subset["avgInsertTime"], label=f"t = {t}")

    plt.xlabel("Número de registros")
    plt.ylabel("Tiempo promedio de inserción (ms)")
    plt.title("Impacto del grado mínimo t en el rendimiento")
    plt.legend()
    plt.savefig(os.path.join(OUTPUT_DIR, "by_degree_insert.png"))
    plt.close()


# --------------------------------------------
# MAIN EXEC
# --------------------------------------------

def main():
    print("Loading benchmark results...")
    df = load_results()

    print("\n=== Resumen general ===")
    print(df.groupby(["keyType", "minDegree"])[["avgInsertTime", "avgSearchTime"]].mean())

    print("\nGenerating plots...")

    plot_insert_time(df)
    plot_search_time(df)
    plot_by_degree(df)

    print(f"\nPlots guardados en {OUTPUT_DIR}/")


if __name__ == "__main__":
    main()
