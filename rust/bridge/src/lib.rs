use uniffi::{export, setup_scaffolding};

setup_scaffolding!("bridge");

#[export]
pub fn rust_format(value: u32) -> String {
    format!("rust_{}", value)
}
