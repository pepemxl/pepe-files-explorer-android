// Entry point invoked by Gradle (rust-android-gradle) to generate the Kotlin bindings
// from the proc-macro metadata embedded in the crate.
fn main() {
    uniffi::uniffi_bindgen_main()
}
