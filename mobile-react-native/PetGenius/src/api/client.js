const API_BASE_URL = 'http://127.0.0.1:8000';

/**
 * Fetches a legal document from the backend.
 * @param {string} documentName - The name of the document (e.g., 'terms_of_service', 'privacy_policy').
 * @returns {Promise<string>} The content of the document.
 */
export const getLegalDocument = async (documentName) => {
  try {
    const response = await fetch(`${API_BASE_URL}/api/legal/${documentName}`);
    if (!response.ok) {
      throw new Error('Failed to fetch document');
    }
    const data = await response.json();
    return data.content;
  } catch (error) {
    console.error('Error fetching legal document:', error);
    throw error;
  }
};

/**
 * Sends the acceptance of terms to the backend.
 * @param {string} documentName - The name of the document being accepted.
 * @param {string} token - The user's authentication token.
 * @returns {Promise<void>}
 */
export const acceptTerms = async (documentName, token) => {
  try {
    const response = await fetch(`${API_BASE_URL}/api/legal/accept-terms`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
      },
      body: JSON.stringify({ document_name: documentName }),
    });
    if (!response.ok) {
      throw new Error('Failed to accept terms');
    }
  } catch (error) {
    console.error('Error accepting terms:', error);
    throw error;
  }
};
