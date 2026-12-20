import { site } from '../site'

/** How to reach the people behind Symphony, for the legal pages. */
export default function Contact() {
  return site.contactEmail
    ? <a href={`mailto:${site.contactEmail}`}>{site.contactEmail}</a>
    : <>abriendo una issue en <a href={site.issuesUrl} rel="noreferrer">GitHub</a></>
}
