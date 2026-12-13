# Build PetSystem JAR from an Android phone

This project includes a GitHub Actions workflow at `.github/workflows/build.yml`.

1. Sign in to GitHub in your phone browser and create a new repository (Public or Private).
2. Extract `PetSystem-source.zip` on your phone.
3. Upload the **contents inside the `PetSystem` folder** to the repository root. The root must contain `pom.xml`, `src/`, and `.github/workflows/build.yml`.
4. Open the repository's **Actions** tab. If prompted, enable GitHub Actions.
5. Open the workflow named **Build PetSystem**. Choose **Run workflow** if it has not run automatically after upload.
6. Wait until the run shows a green check. Open that run, scroll to **Artifacts**, and download `PetSystem-JAR`.
7. Extract the downloaded artifact ZIP. It contains `PetSystem-1.0.0.jar`.
8. Upload that JAR to the server's `plugins/` folder, then restart the Paper server.

Do not upload the source ZIP itself into `plugins/`. Only the built `.jar` belongs there.
