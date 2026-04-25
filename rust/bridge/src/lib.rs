use uniffi::{export, setup_scaffolding};

setup_scaffolding!("bridge");

#[export]
pub fn add(a: u32, b: u32) -> u32 {
    a + b
}
