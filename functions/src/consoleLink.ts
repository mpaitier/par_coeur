// Link to a Firestore document in the Firebase console
export function consoleLink(projectId: string, collection: string, documentId: string): string {
  const path = encodeURIComponent(`/${collection}/${documentId}`);
  return `https://console.firebase.google.com/project/${projectId}/firestore/databases/-default-/data/${path}`;
}
