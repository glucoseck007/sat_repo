export const checkGoogleFormUrlRegex = (url: string): boolean => {
    // Make https:// optional and also allow http://
    const googleFormsRegex = /^(https?:\/\/)?(docs\.google\.com\/forms\/d\/[a-zA-Z0-9_-]+\/edit)$/;
    
    // If URL doesn't start with protocol, prepend https://
    if (!url.startsWith('http://') && !url.startsWith('https://')) {
        url = 'https://' + url;
    }
    
    return googleFormsRegex.test(url);
}