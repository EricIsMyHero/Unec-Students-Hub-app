// Input is normalized by the same Kotlin function used for the rest of the
// catalogue. NUL separates rows. No JVM pointers escape a single JNI call.
use jni::JNIEnv;
use jni::objects::{JByteArray, JObject};
use jni::sys::jbyteArray;
use memchr::memmem::Finder;

fn matching_rows(rows: &[u8], query: &[u8]) -> Vec<u8> {
    let terms: Vec<_> = query
        .split(|&c| c == b' ')
        .filter(|term| !term.is_empty())
        .map(Finder::new)
        .collect();
    rows.split(|&c| c == 0)
        .map(|row| u8::from(terms.iter().all(|term| term.find(row).is_some())))
        .collect()
}

#[unsafe(no_mangle)]
pub extern "system" fn Java_com_example_domain_NativeSearch_matchRows(
    env: JNIEnv,
    _this: JObject,
    rows: JByteArray,
    query: JByteArray,
) -> jbyteArray {
    let Ok(rows) = env.convert_byte_array(rows) else {
        return std::ptr::null_mut();
    };
    let Ok(query) = env.convert_byte_array(query) else {
        return std::ptr::null_mut();
    };
    env.byte_array_from_slice(&matching_rows(&rows, &query))
        .map(|bytes| bytes.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn respects_word_boundaries_between_rows_and_matches_all_terms_in_any_order() {
        let rows = "ikt q26\0test ikt\0q26 test ikt\0\0🌐 ikt".as_bytes();
        assert_eq!(matching_rows(rows, b"ikt q26"), [1, 0, 1, 0, 0]);
        assert_eq!(matching_rows(rows, b"ikt"), [1, 1, 1, 0, 1]);
        assert_eq!(matching_rows(rows, "🌐".as_bytes()), [0, 0, 0, 0, 1]);
        assert_eq!(matching_rows(rows, b""), [1, 1, 1, 1, 1]);
    }
}
