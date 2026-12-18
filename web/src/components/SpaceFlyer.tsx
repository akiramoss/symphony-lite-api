import { Link } from 'react-router'
import type { Space } from '../api'
import { genreLabel, instrumentIcon, instrumentLabel, minLevelLabel, spaceTypeLabel } from '../labels'

/**
 * A space as a sheet with tear-off tabs for its open positions. Hovering or focusing it unfolds a preview
 * with the whole description and the members, without opening the space.
 */
export default function SpaceFlyer({ space }: { space: Space }) {
  const place = [space.city, ...space.genres.map(genreLabel)].filter(Boolean).join(', ')

  return (
    <article className="flyer">
      <Link to={`/spaces/${space.id}`} className="flyer-body">
        <p className="flyer-type">{spaceTypeLabel(space.type)}</p>
        <h3>{space.name}</h3>
        {place && <p className="flyer-place">{place}</p>}
        <p className="flyer-text">{space.description}</p>
        <p className="flyer-members">
          {space.members.length === 1 ? '1 miembro' : `${space.members.length} miembros`}
        </p>
        <div className="flyer-preview" aria-hidden="true">
          <div className="flyer-preview-inner">
            <p className="flyer-full-text">{space.description}</p>
            <p className="flyer-roster">
              <span className="field-label">Tocan aquí: </span>
              {space.members.map((member) => member.username).join(', ')}
            </p>
          </div>
        </div>
      </Link>
      {space.openPositions.length > 0 ? (
        <ul className="tabs" aria-label="Plazas abiertas">
          {space.openPositions.map((position) => (
            <li key={position.id} className="tab">
              <strong><span aria-hidden="true">{instrumentIcon(position.instrument)} </span>{instrumentLabel(position.instrument)}</strong>
              <span>{minLevelLabel(position.minLevel)}</span>
            </li>
          ))}
        </ul>
      ) : (
        <p className="tabs-none">Sin plazas abiertas</p>
      )}
    </article>
  )
}
